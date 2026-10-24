package model;

public class Alumno extends Persona {
    
    private int id_alumno;
    private String codigoAlumno;
    private String carrera;

    public Alumno(){}

    public Alumno(String nombre, String apellido, int edad, String dni, String correo, String codigoAlumno, String carrera){
        super(nombre, apellido, edad, dni, correo);

        this.codigoAlumno = codigoAlumno;
        this.carrera = carrera;
    }
     
    //Getter
     public int getId_Alumno(){
         return id_alumno;   
        }
    public String getCodigoAlumno(){
         return codigoAlumno;   
        }
    public String getCarrera(){
         return carrera;   
        }

    //Setter
        public void setId_Alumno(int id_alumno){
            this.id_alumno = id_alumno;
        }
        public void setCodigoAlumno(String codigoAlumno){
            this.codigoAlumno = codigoAlumno;
        }
        public void setCarrera(String carrera){
            this.carrera = carrera;
        }
}
