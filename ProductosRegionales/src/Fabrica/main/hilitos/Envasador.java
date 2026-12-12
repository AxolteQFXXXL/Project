package hilitos;

import java.util.Random;

import Control.Fabrica;
import materias.Producto;

public class Envasador implements Runnable{
    private Fabrica miTrabajo;
    Producto[] activoEnvasar = new Producto[1];
    private int productosMax;
    private int realizados = 0;
    private boolean [] listo = {false};
    private Random ram = new Random();
    private char miTipoProducto;

    public Envasador(Fabrica f, char mi){
        this.miTrabajo=f;
        this.miTipoProducto=mi;
    }

    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try{
            while(!listo[0]){
                miTrabajo.tomarProducto(activoEnvasar, miTipoProducto, listo);
                System.out.println(name+" a tomado un producto para envasar. ");

                if(activoEnvasar[0]!=null) activoEnvasar[0].setSellado(ram.nextBoolean());
                System.out.println(name+" ha sellado el producto de la ostia. ");
                Thread.sleep(900);

                miTrabajo.ingresarProductoEnvasado(activoEnvasar, listo);
                
                activoEnvasar[0] = null;
                System.out.println(name+" ha enviado un producto ");
                
                Thread.sleep(400);

            }
            System.out.println(name+" ha terminado su jornada...");

        }catch(InterruptedException e){e.printStackTrace();}
    }
    
}
