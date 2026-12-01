package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.repository.ProjetRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetServiceImplTest {

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetServiceImpl projetService;

    @Test
    void addProjet_enregistreLeProjet() {
        Projet p = Projet.builder().sujet("DevOps").build();
        when(projetRepository.save(p)).thenReturn(p);

        assertEquals("DevOps", projetService.addProjet(p).getSujet());
        verify(projetRepository).save(p);
    }

    @Test
    void updateProjet_enregistreLesModifications() {
        Projet p = Projet.builder().id(1L).sujet("CI/CD").build();
        when(projetRepository.save(p)).thenReturn(p);

        assertEquals("CI/CD", projetService.updateProjet(p).getSujet());
    }

    @Test
    void deleteProjet_appelleDeleteById() {
        projetService.deleteProjet(3L);

        verify(projetRepository).deleteById(3L);
    }

    @Test
    void getProjetById_existant() {
        Projet p = Projet.builder().id(1L).sujet("DevOps").build();
        when(projetRepository.findById(1L)).thenReturn(Optional.of(p));

        assertEquals(1L, projetService.getProjetById(1L).getId());
    }

    @Test
    void getProjetById_inexistant_retourneNull() {
        when(projetRepository.findById(5L)).thenReturn(Optional.empty());

        assertNull(projetService.getProjetById(5L));
    }

    @Test
    void getAllProjets_retourneLaListe() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet()));

        assertEquals(1, projetService.getAllProjets().size());
    }
}
