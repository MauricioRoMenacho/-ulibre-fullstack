package pe.ulima.ulibre.be.dto;

import java.util.List;

/** Resultado de la validacion de acceso (HU-04). */
public class ValidacionResponseDTO {
    private boolean usuarioValido;
    private boolean vehiculoAutorizado;
    private boolean aprobado;
    private String motivo;
    private UsuarioDTO usuario;
    private List<VehiculoDTO> vehiculos;

    public boolean isUsuarioValido() { return usuarioValido; }
    public void setUsuarioValido(boolean usuarioValido) { this.usuarioValido = usuarioValido; }
    public boolean isVehiculoAutorizado() { return vehiculoAutorizado; }
    public void setVehiculoAutorizado(boolean vehiculoAutorizado) { this.vehiculoAutorizado = vehiculoAutorizado; }
    public boolean isAprobado() { return aprobado; }
    public void setAprobado(boolean aprobado) { this.aprobado = aprobado; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public UsuarioDTO getUsuario() { return usuario; }
    public void setUsuario(UsuarioDTO usuario) { this.usuario = usuario; }
    public List<VehiculoDTO> getVehiculos() { return vehiculos; }
    public void setVehiculos(List<VehiculoDTO> vehiculos) { this.vehiculos = vehiculos; }
}
