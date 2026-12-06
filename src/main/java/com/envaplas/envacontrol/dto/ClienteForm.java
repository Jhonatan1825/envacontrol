package com.envaplas.envacontrol.dto;

import com.envaplas.envacontrol.model.Cliente;
import com.envaplas.envacontrol.model.TipoDocumento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** HU-02: formulario de cliente. */
public class ClienteForm {

    @NotNull(message = "Seleccione el tipo de documento")
    private TipoDocumento tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 11, message = "Máximo 11 caracteres")
    private String numeroDocumento;

    @NotBlank(message = "El nombre o razón social es obligatorio")
    @Size(max = 150, message = "Máximo 150 caracteres")
    private String nombre;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 20, message = "Máximo 20 caracteres")
    private String telefono;

    @Size(max = 200, message = "Máximo 200 caracteres")
    private String direccion;

    public static ClienteForm desde(Cliente c) {
        ClienteForm f = new ClienteForm();
        f.tipoDocumento = c.getTipoDocumento();
        f.numeroDocumento = c.getNumeroDocumento();
        f.nombre = c.getNombre();
        f.telefono = c.getTelefono();
        f.direccion = c.getDireccion();
        return f;
    }

    public TipoDocumento getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(TipoDocumento tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
}
