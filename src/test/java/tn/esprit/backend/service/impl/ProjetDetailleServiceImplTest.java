package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Projet;
import tn.esprit.backend.entity.ProjetDetaille;
import tn.esprit.backend.repository.ProjetDetailleRepository;
import tn.esprit.backend.repository.ProjetRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock
    ProjetDetailleRepository projetDetailleRepository;

    @Mock
    ProjetRepository projetRepository;

    @InjectMocks
    ProjetDetailleServiceImpl projetDetailleService;

    private ProjetDetaille detail() {
        return ProjetDetaille.builder()
                .id(1L)
                .description("API REST")
                .technologie("Spring Boot")
                .coutProvisoire(1500.0)
                .dateDebut(LocalDate.of(2026, 12, 1))
                .build();
    }

    @Test
    void addProjetDetaille_enregistreLeDetail() {
        ProjetDetaille d = detail();
        when(projetDetailleRepository.save(d)).thenReturn(d);

        assertEquals("Spring Boot", projetDetailleService.addProjetDetaille(d).getTechnologie());
    }

    @Test
    void updateProjetDetaille_enregistreLesModifications() {
        ProjetDetaille d = detail();
        d.setCoutProvisoire(2000.0);
        when(projetDetailleRepository.save(d)).thenReturn(d);

        assertEquals(2000.0, projetDetailleService.updateProjetDetaille(d).getCoutProvisoire());
    }

    @Test
    void deleteProjetDetaille_appelleDeleteById() {
        projetDetailleService.deleteProjetDetaille(1L);

        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getProjetDetailleById_existant_et_inexistant() {
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail()));
        when(projetDetailleRepository.findById(8L)).thenReturn(Optional.empty());

        assertEquals("API REST", projetDetailleService.getProjetDetailleById(1L).getDescription());
        assertNull(projetDetailleService.getProjetDetailleById(8L));
    }

    @Test
    void getAllProjetsDetailles_retourneLaListe() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(detail(), detail()));

        assertEquals(2, projetDetailleService.getAllProjetsDetailles().size());
    }

    @Test
    void getProjetDetaillesByProjet_filtreParProjet() {
        when(projetDetailleRepository.findByProjetId(3L)).thenReturn(List.of(detail()));

        assertEquals(1, projetDetailleService.getProjetDetaillesByProjet(3L).size());
    }

    @Test
    void assignProjetDetailleToProjet_associeLeProjet() {
        ProjetDetaille d = detail();
        Projet p = Projet.builder().id(3L).sujet("DevOps").build();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(d));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(p));
        when(projetDetailleRepository.save(any(ProjetDetaille.class))).thenAnswer(inv -> inv.getArgument(0));

        ProjetDetaille result = projetDetailleService.assignProjetDetailleToProjet(1L, 3L);

        assertEquals(3L, result.getProjet().getId());
    }
}
