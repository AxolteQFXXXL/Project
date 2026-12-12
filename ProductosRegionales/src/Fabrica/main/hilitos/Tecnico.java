package hilitos;

import java.util.Random;
import java.util.concurrent.BrokenBarrierException;

import Control.Estacion;
import Control.Fabrica;

public class Tecnico implements Runnable{
    //Fabrica miTrabajo;
    private Estacion miEquipo;
    private Random ram = new Random();

    public Tecnico( Estacion c){
        this.miEquipo = c;
    }
    
    public void run(){
        String name = Thread.currentThread().getName();
        try{
            while(miEquipo.cerrarEstacion()!=1){
                miEquipo.tomarLosProductos();
                System.out.println(name+" Me voy a Alistar!!!");
                Thread.sleep(ram.nextInt(1600, 2000));
                
                miEquipo.terminarDePrepararse();

                Thread.sleep(400);
                miEquipo.revisarProducto();

                Thread.sleep(600);
            }
            System.out.println(name+" ha terminado su jornada...");
            
        }catch(BrokenBarrierException be){be.printStackTrace();}
        catch(InterruptedException e){e.printStackTrace();}

    }
}
