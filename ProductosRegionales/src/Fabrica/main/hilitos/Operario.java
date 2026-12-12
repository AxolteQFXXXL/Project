package hilitos;

import java.util.ArrayList;
import java.util.Random;

import Control.Fabrica;
import materias.Producto;
import materias.porciones.Porcion;

public class Operario implements Runnable{
    //private Porcion [] porcino = new Porcion[1];
    private ArrayList<Porcion> porcino = new ArrayList<>();
    private int productosMax;
    private int realizados = 0;
    private Fabrica miTrabajo;
    private Random ram = new Random();
    //private char activo;

    public Operario(Fabrica f, int cant){
        this.miTrabajo=f;
        this.productosMax=cant;
    }

    @Override 
    public void run(){
        String name = Thread.currentThread().getName();
        try{
            while(realizados<productosMax){
                miTrabajo.tomarPorcionElaborar(porcino, ram.nextInt(3,5));
                System.out.println(name+" ha toma x porciones.");

                Thread.sleep(1100);
                int cantIngre = porcino.size();
                
                miTrabajo.ponerProducto(crearProducto(cantIngre));
                
                System.out.println(name+" ha puesto un producto en la cinta.");
                realizados++;
                Thread.sleep(400);
            }

            System.out.println(name+" dice: Termine mi jornada...");
        
        }catch(InterruptedException e){e.printStackTrace();}
    }

    private Producto crearProducto(int size){
        Producto activo = null;
        byte i = 0;
        if(size >=5){

            char aspecto = (char)('b'+ram.nextInt(2)) ;
            activo = new Producto(ram.nextInt(2,5), 'b' , aspecto);
        }else if(size>=1 && size<5){

            char aspecto = (char)('b'+ram.nextInt(2)) ;
            activo = new Producto(ram.nextInt(2,5), 'a', aspecto);
        }
        
        while(i<size){
            porcino.removeFirst();
            i++;
        }

        System.out.println(Thread.currentThread().getName()+" ha creado su producto "+(realizados+1));
        return activo;
    }
    
}
