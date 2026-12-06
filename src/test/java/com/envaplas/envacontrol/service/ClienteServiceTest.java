package com.envaplas.envacontrol.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.envaplas.envacontrol.dto.ClienteForm;
import com.envaplas.envacontrol.model.Cliente;
import com.envaplas.envacontrol.model.TipoDocumento;
import com.envaplas.envacontrol.repository.ClienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ClienteServiceTest {

    @Mock
    ClienteRepository clientes;

    @InjectMocks
    ClienteService service;

    private ClienteForm form(TipoDocumento tipo, String numero) {
        ClienteForm f = new ClienteForm();
        f.setTipoDocumento(tipo);
        f.setNumeroDocumento(numero);
        f.setNombre("Cliente de prueba");
        f.setTelefono("999111222");
        return f;
    }

    @Test
    void rucConDiezDigitosSeRechaza() {
        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> service.crear(form(TipoDocumento.RUC, "2000000001")));
        assertEquals("El RUC debe tener 11 dígitos", e.getMessage());
        verify(clientes, never()).save(any(Cliente.class));
    }

    @Test
    void dniConOchoDigitosSeGuarda() {
        when(clientes.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));
        Cliente c = service.crear(form(TipoDocumento.DNI, "12345678"));
        assertEquals("12345678", c.getNumeroDocumento());
    }

    @Test
    void documentoRepetidoSeRechaza() {
        when(clientes.existsByNumeroDocumento("12345678")).thenReturn(true);
        assertThrows(ReglaNegocioException.class, () -> service.crear(form(TipoDocumento.DNI, "12345678")));
    }
}
