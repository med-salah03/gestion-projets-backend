package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.Entreprise;
import tn.esprit.backend.repository.EntrepriseRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EntrepriseServiceImplTest {

    @Mock
    EntrepriseRepository entrepriseRepository;

    @InjectMocks
    EntrepriseServiceImpl entrepriseService;

    @Test
    void addEntreprise_enregistreEtRetourneLEntreprise() {
        Entreprise e = Entreprise.builder().nom("Esprit").adresse("Tunis").build();
        when(entrepriseRepository.save(e)).thenReturn(e);

        Entreprise result = entrepriseService.addEntreprise(e);

        assertEquals("Esprit", result.getNom());
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise_enregistreLesModifications() {
        Entreprise e = Entreprise.builder().id(1L).nom("Nouveau nom").build();
        when(entrepriseRepository.save(e)).thenReturn(e);

        assertEquals("Nouveau nom", entrepriseService.updateEntreprise(e).getNom());
    }

    @Test
    void deleteEntreprise_appelleDeleteById() {
        entrepriseService.deleteEntreprise(1L);

        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_existante() {
        Entreprise e = Entreprise.builder().id(1L).nom("Esprit").build();
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));

        assertEquals("Esprit", entrepriseService.getEntrepriseById(1L).getNom());
    }

    @Test
    void getEntrepriseById_inexistante_retourneNull() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());

        assertNull(entrepriseService.getEntrepriseById(99L));
    }

    @Test
    void getAllEntreprises_retourneLaListe() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(new Entreprise(), new Entreprise()));

        assertEquals(2, entrepriseService.getAllEntreprises().size());
    }
}
