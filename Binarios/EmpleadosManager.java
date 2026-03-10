/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Binarios;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Calendar;
import java.util.Date;

/**
 *
 * @author hermi
 */
public class EmpleadosManager {
    /*
    Formato del archivo de empleado y archivo
    (Archivo) 
    Formato: 
    1- File Codigos;
    int code -> 4 bytes Mantener
    2- File Empleados.emp;
    int code -> puede cambiar
    String name
    double salary
    -fecha de contratacion-
    long fechaContratacion
    -fecha de despido-
    long fechaDespido
    Son importantes, porque nos actualiza cuando agregamos un empleado, para el proceso de empleados.emp
    */
    
    private RandomAccessFile rcods, remps;
    
    public EmpleadosManager(){
        File mf=new File("Company");
        mf.mkdir(); //Sin s porque solo vamos a crear esta carpeta nada mas
        try {
            rcods=new RandomAccessFile("Company/codigos.emp","rw");
            remps=new RandomAccessFile("Company/empleados.emp","rw");
        
        //Inicializar un dato para el archivo de codigo    
            initCode();
            
        } catch (IOException ex) {
            System.out.println("Error: " + ex.getMessage());
        }
    }
    
    //Como estamos trabajando con funciones seria con un throws y no un try catch
    private void initCode() throws IOException { //inicializar parte de un codigo
        if(rcods.length() == 0){
           rcods.writeInt(1);
        }
    }
    
    //Este si lo va a manipular el codigo, indica el codigo disponible, aqui mismo devuelve cual es el codigo disponible
    private int getCode() throws IOException {
        rcods.seek(0); //seek es mover el puntero
        int code = rcods.readInt(); //lee el primer dato
        rcods.seek(0);
        rcods.writeInt(code+1);
        /*
        read, write y seek, mueven el puntero
        */
        
        return code;
    }
    
    /*
    Formato para empleados.emp
    int code
    String name
    double salary
    long fechaContratacion
    long fechaDespido
    */
    
    public void addEmployee(String name, double salary) throws IOException{
        remps.seek(remps.length());
        int code=getCode();
        remps.writeInt(code); //int code
        remps.writeUTF(name); //string name
        remps.writeDouble(salary); //double salaray
        remps.writeLong(Calendar.getInstance().getTimeInMillis());//long fehcacontratacion
        remps.writeLong(0);//long fechadespido
        createEmployeeFolder(code);
        //Crear Folder del Empleado
    }
    
    private String employeeFolder(int code){ //participacion de la direccion
        return "company/empleado"+code;
    }
    
    //funcion para crear el archivo de ventas
    private RandomAccessFile salesFileFor(int code) throws IOException{ //ventas del ano de cada empleado
        //direccion padre
        String dirPadre = employeeFolder(code);
        int year = Calendar.getInstance().get(Calendar.YEAR);
        String dir = dirPadre+"/ventas"+year+".emp";
        
        return new RandomAccessFile(dir,"rw");
    }
    
    /*
    Formato de archivo de ventas
    ventasYear.emp
    double saldo
    boolean estadoPago
    //es por mes
    */
    
    private void createYearSaleFileFor(int code) throws IOException{
        RandomAccessFile rventa = salesFileFor(code);
        if(rventa.length() == 0){
            for(int mes=0;mes <12;mes++){
                rventa.writeDouble(0);
                rventa.writeBoolean(false);
            }
        }
    }
    
    //random access file no crea archivos, solo para archivos(referente a binario), file permite crear folder en files
    
    private void createEmployeeFolder(int code) throws IOException{
        File dir = new File(employeeFolder(code));
        dir.mkdir();
        
        createYearSaleFileFor(code);
    }
    
    /*
    Imprimir
    Codigo - nombre - salario - fecha contratacin
    */
    
    public void employeeList() throws IOException{
        remps.seek(0); //mover el puntero ya que agregar en uno el puntero se queda ahi
        
        System.out.println("\n=== EMPLEADOS ACTIVOS ===");
        System.out.println("Codigo | Nombre | Salario | Fecha Contratacion");
        System.out.println("-----------------------------------------------");
        
        while(remps.getFilePointer() < remps.length()){ //getFilePointer, busca la posicion del puntero, inicia en cero porque asi lo estoy iniciando
            int code = remps.readInt();
            String name = remps.readUTF();
            Double salary = remps.readDouble();
            Date dateH = new Date(remps.readLong());
            
            if(remps.readLong() == 0){
                System.out.println(code + " - " + name + " - $" + salary + " - " + dateH);
                
            }
        }
    }
    
    //metodo PARA SABER SI EL EMPLEADO ESTA ACTIVO
    private boolean isEmployeeActive(int code) throws IOException{
        remps.seek(0);
        while(remps.getFilePointer()<remps.length()){ //getfilepointer dice donde esta puntero, y se compara con el tamano final, permite analizar el tamano
            int cod = remps.readInt();
            long pos = remps.getFilePointer();
            remps.readUTF(); //nombre
            remps.skipBytes(16); //salario (8) + fecha contratacion (8), skipea datos que ya sabemos.
        
        if(remps.readLong() == 0 && cod == code){
            remps.seek(pos); //es para poder hacer cambios si existen cambios despues del codigo
            return true;
            }
        }
        return false;
    }
    
    public boolean fireEmployee(int code) throws IOException{
        if(isEmployeeActive(code)){
            String name= remps.readUTF();
            remps.skipBytes(16);
            remps.writeLong(new Date().getTime());
            System.out.println("Despidiendo a: "+name);
            return true;
        }
        return false;
    }
    
    public void addSaleTo(int code,double ven) throws IOException{
        if(isEmployeeActive(code)){
            RandomAccessFile sales=salesFileFor(code);
            
            //por registro 9 bytes
            // 8 bytes double + 1 bye boolean = 9 bytes
            int pos=Calendar.getInstance().get(Calendar.MONTH)*9;
            sales.seek(pos);
            
            double monto=sales.readDouble();
            sales.seek(pos);
            sales.writeDouble(monto+ven);
            
        }
    }
    
    //Funcion para abrir o crear el archivo donde se guardan los recibos de un empleado
    private RandomAccessFile billsFileFor(int code) throws IOException{
        String dirPadre= employeeFolder(code);
        String path= dirPadre+"/recibos.emp";
        return new RandomAccessFile(path,"rw");
    }
    
    //Metodo para saber si el empleado ya fue pagado en ese mes
    public boolean isEmployeePayed(int code) throws IOException{
        try(RandomAccessFile sales= salesFileFor(code)){
            int mes= Calendar.getInstance().get(Calendar.MONTH);
            sales.seek((mes*9)+8);
            return sales.readBoolean();
        }
    }
    
    //Metodo para realizar el proceso de pago
    public void PayEmployee(int code) throws IOException{
        if(isEmployeeActive(code)&&!isEmployeePayed(code)){
            int mes= Calendar.getInstance().get(Calendar.MONTH);
            int año= Calendar.getInstance().get(Calendar.YEAR);
            double ventas= 0;
            
            try(RandomAccessFile sales= salesFileFor(code)){
                sales.seek(mes*9);
                ventas= sales.readDouble();
                sales.writeBoolean(true);
            }
            
            String name= remps.readUTF();
            double salarioBase= remps.readDouble();
            
            double sueldo = salarioBase + (ventas * 0.10);
            double deduccion = sueldo * 0.035;
            double total = sueldo-deduccion;
            
            try(RandomAccessFile bills= billsFileFor(code)){
                bills.seek(bills.length());
                bills.writeLong(new Date().getTime());
                bills.writeDouble(sueldo);
                bills.writeDouble(deduccion);
                bills.writeInt(año);
                bills.writeInt(mes);
            }
            System.out.println("Empleado ["+name+"] se le pago Lps. ["+total+"]");
        }else{
            System.out.println("No se pudo pagar al empleado.");
        }
    }
    
    //Metodo para generar el reporte completo del empleado
    public void printEmployee(int code)throws IOException{
        if(isEmployeeActive(code)){
            int cod= remps.readInt();
            String name= remps.readUTF();
            double salary= remps.readDouble();
            Date dateH = new Date(remps.readLong());
            
            System.out.println("\n*****REPORTE DE EMPLEADO*****");
            System.out.println("Codigo: "+cod);
            System.out.println("Nombre: "+name);
            System.out.println("Salario: "+salary);
            System.out.println("Fecha de Contratacion: "+dateH);
            
            double totalAnual= 0;
            System.out.println("\n*****VENTAS DEL AÑO ACTUAL*****");
            try(RandomAccessFile sales= salesFileFor(code)){
                for(int contador=0;contador<12;contador++){
                    double ventasMes= sales.readDouble();
                    sales.readBoolean();
                    System.out.println("Mes "+(contador+1)+" : "+ventasMes);
                    totalAnual += ventasMes;
                }
            }
            System.out.println("Total de ventas del año: "+totalAnual);
            
            int contadorRecibos=0;
            try(RandomAccessFile bills= billsFileFor(code)){
                //registro= 8+8+8+4+4= 32
                contadorRecibos=(int)(bills.length()/32);
            }
            System.out.println("Total de pagos realizados: "+contadorRecibos);
        }else{
            System.out.println("Emplead no exista o esta inactivo.");
        }
    }
    
}
