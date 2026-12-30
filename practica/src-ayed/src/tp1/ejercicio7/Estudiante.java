package tp1.ejercicio7;

import java.util.Objects;

public class Estudiante {
	private String nombre;
	private String apellido; 
	private String comision;
	private String email;
	private String direccion;
	
	public Estudiante() {
		
	}
	
	public Estudiante(String nombre, String apellido, String comision, String email, String direccion) {
		super();
		this.nombre = nombre;
		this.apellido = apellido;
		this.comision = comision;
		this.email = email;
		this.direccion = direccion;
	}


	public String getNombre() {
		return nombre;
	}


	public void setNombre(String nombre) {
		this.nombre = nombre;
	}


	public String getApellido() {
		return apellido;
	}


	public void setApellido(String apellido) {
		this.apellido = apellido;
	}


	public String getComision() {
		return comision;
	}


	public void setComision(String comision) {
		this.comision = comision;
	}


	public String getEmail() {
		return email;
	}


	public void setEmail(String email) {
		this.email = email;
	}


	public String getDireccion() {
		return direccion;
	}


	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}
	
	
	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Estudiante other = (Estudiante) obj;
		return Objects.equals(apellido, other.apellido) && Objects.equals(comision, other.comision)
				&& Objects.equals(direccion, other.direccion) && Objects.equals(email, other.email)
				&& Objects.equals(nombre, other.nombre);
	}

	@Override
	public int hashCode() {
		return Objects.hash(nombre, apellido, comision, email, direccion);
	}

	public String tusDatos() {
	    String aux = "";
	    aux = "* Alumno/a: " + this.getApellido() + " " + this.getNombre() + "\n" +
	          "- Comisión: " + this.getComision() + "\n" +
	          "- Email: " + this.getEmail() + "\n" +
	          "- Dirección: " + this.getDireccion();
	    return aux;
	
	}
}
