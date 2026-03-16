package com.btgpactual.fondos.service;

import com.btgpactual.fondos.model.Fondo;
import com.btgpactual.fondos.repository.FondoRepository;
import com.btgpactual.fondos.service.impl.FondoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FondoServiceImplTest {

    @Mock
    private FondoRepository fondoRepository;

    private FondoService fondoService;

    @BeforeEach
    void setUp() {
        fondoService = new FondoServiceImpl(fondoRepository);
    }

    @Test
    void listarFondos_delegaAlRepositorio() {
        Fondo f = Fondo.builder().id(1L).nombre("FONDO1").montoMinimoVinculacion(75000L).categoria("FPV").build();
        when(fondoRepository.findAll()).thenReturn(List.of(f));

        List<Fondo> result = fondoService.listarFondos();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getNombre()).isEqualTo("FONDO1");
        verify(fondoRepository).findAll();
    }

    @Test
    void obtenerPorId_retornaOptionalVacíoSiNoExiste() {
        when(fondoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThat(fondoService.obtenerPorId(99L)).isEmpty();
        verify(fondoRepository).findById(99L);
    }

    @Test
    void obtenerPorId_retornaFondoSiExiste() {
        Fondo f = Fondo.builder().id(1L).nombre("FONDO1").montoMinimoVinculacion(75000L).categoria("FPV").build();
        when(fondoRepository.findById(1L)).thenReturn(Optional.of(f));

        assertThat(fondoService.obtenerPorId(1L)).contains(f);
        verify(fondoRepository).findById(1L);
    }
}
