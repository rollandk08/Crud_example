package model;

public class Persona {
    
    private int id_persona;
    private String nombre;
    private String apellido;
    private int edad;
    private String dni;
    private String correo;

    public Persona(){}

    public Persona(String nombre, String apellido, int edad, String dni, String correo){
        this.nombre = nombre;
        this.apellido = apellido;
        this.edad = edad;
        this.dni = dni;
        this.correo = correo;
    }

    // Getter
        public int getId_Persona(){
         return id_persona;   
        }
        public String getNombre(){
         return nombre;   
        }
        public String getApellido(){
         return apellido;   
        }
        public int getEdad(){
         return edad;   
        }
        public String getDni(){
         return dni;   
        }
        public String getCorreo(){
         return correo;   
        }

    //Setter
        public void setId_Persona(int id_persona){
            this.id_persona = id_persona;
        }
        public void setNombre(String nombre){
            this.nombre = nombre;
        }
        public void setApellido(String apellido){
            this.apellido = apellido;
        }
        public void setEdad(int edad){
            this.edad = edad;
        }
        public void setDni(String dni){
            this.dni = dni;
        }
        public void setCorreo(String correo){
            this.correo = correo;
        }

}
