package model;

import java.math.BigDecimal;

public class Profesor extends Persona  {
    private int id_profesor;
    private String especialidad;
    private BigDecimal sueldo;

    public Profesor(){}

    public Profesor(String nombre, String apellido, int edad, String dni, String correo, String especialidad, BigDecimal sueldo){
       super(nombre, apellido, edad, dni, correo);
        
       this.especialidad = especialidad;
       this.sueldo = sueldo;
    }


    //Getter
    public int getId_Profesor(){
         return id_profesor;   
        }
    public String getEspecialidad(){
         return especialidad;   
        }
    public BigDecimal getSueldo(){
         return sueldo;   
        }
    
    
    //Setter
    public void setId_Profesor(int id_profesor){
        this.id_profesor = id_profesor;
    }
    public void setEspecialidad(String especialidad){
                this.especialidad = especialidad;
            }
    public void setSueldo(BigDecimal sueldo){
                this.sueldo = sueldo;
            }
}
