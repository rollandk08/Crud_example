package model;

public class Curso {
    private int id_curso;
    private int id_profesor;
    private String nombre_curso;
    private int creditos;
    private String nombre_profesor;
    private String apellido_profesor;

    public Curso(){}

    public Curso(int id_profesor, String nombre_curso, int creditos){
        this.id_profesor = id_profesor;
        this.nombre_curso = nombre_curso;
        this.creditos = creditos;
    }

    //getter
    public int getId_Curso(){
        return id_curso;
    }
    public int getId_Profesor(){
        return id_profesor;
    }
    public String getNombre_Curso(){
        return nombre_curso;
    }
    public int getCreditos(){
        return creditos;
    }
    public String getNombre_Profesor(){
        return nombre_profesor;
    }
    public String getApellido_Profesor(){
        return apellido_profesor;
    } 
    
    //Setters
    public void setId_Curso(int id_curso){
        this.id_curso = id_curso;
    }
    public void setId_Profesor(int id_profesor){
        this.id_profesor = id_profesor;
    }
    public void setNombre_Curso(String nombre_curso){
        this.nombre_curso = nombre_curso;
    }
    public void setCreditos(int creditos){
        this.creditos = creditos;
    }
    public void setNombre_Profesor(String nombre_profesor){
        this.nombre_profesor = nombre_profesor;
    }
    public void setApellido_Profesor(String apellido_profesor){
        this.apellido_profesor = apellido_profesor;
    }

}
