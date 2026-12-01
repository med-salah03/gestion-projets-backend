package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.entity.Equipe;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.EntrepriseRepository;
import tn.esprit.backend.repository.EquipeRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipeServiceImplTest {

    @Mock
    EquipeRepository equipeRepository;

    @Mock
    EntrepriseRepository entrepriseRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    EquipeServiceImpl equipeService;

    @Test
    void addEquipe_enregistreLEquipe() {
        Equipe eq = Equipe.builder().nom("Equipe A").specialite("Backend").build();
        when(equipeRepository.save(eq)).thenReturn(eq);

        assertEquals("Equipe A", equipeService.addEquipe(eq).getNom());
    }

    @Test
    void updateEquipe_enregistreLesModifications() {
        Equipe eq = Equipe.builder().id(1L).specialite("Frontend").build();
        when(equipeRepository.save(eq)).thenReturn(eq);

        assertEquals("Frontend", equipeService.updateEquipe(eq).getSpecialite());
    }

    @Test
    void deleteEquipe_appelleDeleteById() {
        equipeService.deleteEquipe(2L);

        verify(equipeRepository).deleteById(2L);
    }

    @Test
    void getEquipeById_existante_et_inexistante() {
        Equipe eq = Equipe.builder().id(1L).build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(eq));
        when(equipeRepository.findById(9L)).thenReturn(Optional.empty());

        assertNotNull(equipeService.getEquipeById(1L));
        assertNull(equipeService.getEquipeById(9L));
    }

    @Test
    void getAllEquipes_retourneLaListe() {
        when(equipeRepository.findAll()).thenReturn(List.of(new Equipe(), new Equipe()));

        assertEquals(2, equipeService.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise_filtreParEntreprise() {
        when(equipeRepository.findByEntrepriseId(1L)).thenReturn(List.of(new Equipe()));

        assertEquals(1, equipeService.getEquipesByEntreprise(1L).size());
    }

    @Test
    void assignEquipeToEntreprise_associeLEntreprise() {
        Equipe eq = new Equipe();
        Entreprise ent = Entreprise.builder().id(4L).nom("Esprit").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(eq));
        when(entrepriseRepository.findById(4L)).thenReturn(Optional.of(ent));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToEntreprise(1L, 4L);

        assertEquals("Esprit", result.getEntreprise().getNom());
    }

    @Test
    void assignEquipeToProjet_ajouteLeProjet() {
        Equipe eq = new Equipe();
        Projet p = Projet.builder().id(7L).sujet("DevOps").build();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(eq));
        when(projetRepository.findById(7L)).thenReturn(Optional.of(p));
        when(equipeRepository.save(any(Equipe.class))).thenAnswer(inv -> inv.getArgument(0));

        Equipe result = equipeService.assignEquipeToProjet(1L, 7L);

        assertTrue(result.getProjets().contains(p));
    }
}
