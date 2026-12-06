package com.envaplas.envacontrol.service;

import com.envaplas.envacontrol.dto.ClienteForm;
import com.envaplas.envacontrol.model.Cliente;
import com.envaplas.envacontrol.model.TipoDocumento;
import com.envaplas.envacontrol.repository.ClienteRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** HU-02: registro y mantenimiento de clientes. */
@Service
public class ClienteService {

    private final ClienteRepository clientes;

    public ClienteService(ClienteRepository clientes) {
        this.clientes = clientes;
    }

    /** CA3: búsqueda por nombre o documento; sin texto devuelve todos. */
    @Transactional(readOnly = true)
    public List<Cliente> buscar(String texto) {
        if (texto == null || texto.isBlank()) {
            return clientes.findAllByOrderByNombreAsc();
        }
        String t = texto.trim();
        return clientes.findByNombreContainingIgnoreCaseOrNumeroDocumentoContainingOrderByNombreAsc(t, t);
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return clientes.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Cliente obtener(Long id) {
        return clientes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));
    }

    @Transactional
    public Cliente crear(ClienteForm f) {
        validar(f, null);
        Cliente c = new Cliente();
        aplicar(c, f);
        return clientes.save(c);
    }

    @Transactional
    public Cliente actualizar(Long id, ClienteForm f) {
        Cliente c = clientes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));
        validar(f, id);
        aplicar(c, f);
        return c;
    }

    /** CA4: un cliente desactivado conserva su información pero no recibe precios nuevos. */
    @Transactional
    public Cliente cambiarEstado(Long id) {
        Cliente c = clientes.findById(id).orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));
        c.setActivo(!c.isActivo());
        return c;
    }

    /** CA2: RUC de 11 dígitos, DNI de 8 dígitos y documento no repetido. */
    private void validar(ClienteForm f, Long excluirId) {
        String numero = f.getNumeroDocumento().trim();
        if (f.getTipoDocumento() == TipoDocumento.RUC && !numero.matches("\\d{11}")) {
            throw new ReglaNegocioException("numeroDocumento", "El RUC debe tener 11 dígitos");
        }
        if (f.getTipoDocumento() == TipoDocumento.DNI && !numero.matches("\\d{8}")) {
            throw new ReglaNegocioException("numeroDocumento", "El DNI debe tener 8 dígitos");
        }
        boolean existe = excluirId == null
                ? clientes.existsByNumeroDocumento(numero)
                : clientes.existsByNumeroDocumentoAndIdNot(numero, excluirId);
        if (existe) {
            throw new ReglaNegocioException("numeroDocumento", "Ya existe un cliente con ese documento");
        }
    }

    private void aplicar(Cliente c, ClienteForm f) {
        c.setTipoDocumento(f.getTipoDocumento());
        c.setNumeroDocumento(f.getNumeroDocumento().trim());
        c.setNombre(f.getNombre().trim());
        c.setTelefono(f.getTelefono().trim());
        c.setDireccion(f.getDireccion() == null || f.getDireccion().isBlank() ? null : f.getDireccion().trim());
    }
}
