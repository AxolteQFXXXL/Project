package Control;

import java.util.ArrayList;
import java.util.concurrent.BrokenBarrierException;
import java.util.concurrent.CyclicBarrier;

import materias.Producto;

public class Estacion {
    private CyclicBarrier ciclo;
    private CyclicBarrier revisionLista;
    private Fabrica trabajo;
    private ArrayList<Producto> aRevisar = new ArrayList<>();
    //private ArrayList<Producto> productos = new ArrayList<>();
    private int numero;
    private byte [] listo = {0};
    private boolean enProceso = false, yoReviso = false;

    public Estacion( Fabrica t, int maxTecnicos, int valor){
        this.trabajo = t;
        this.numero = valor;
        this.ciclo=new CyclicBarrier(maxTecnicos);
        this.revisionLista = new CyclicBarrier(maxTecnicos);

    }

    public synchronized byte cerrarEstacion(){ return listo[0];}

    public synchronized void tomarLosProductos()
    throws InterruptedException{

        if(listo[0]==0){
            if(!enProceso) {
                this.enProceso=true;
                trabajo.tomarEnvasados(aRevisar);
            }
        }
        
    }

    public void terminarDePrepararse()
    throws InterruptedException, BrokenBarrierException{
        
        if(listo[0]==0){
            /* Aqui terminan de prepar sus instrumentos...*/
            System.out.println(Thread.currentThread().getName()+" espera a sus companeros!!");
            ciclo.await(); //aqui espera a su companero.
        }
        
    }

    public void revisarProducto()
    throws InterruptedException, BrokenBarrierException{

        if(listo[0]==0){
            synchronized(this){
                if(!yoReviso){
                    this.yoReviso=true;
                    System.out.println(Thread.currentThread().getName()+" Va a revisar Paquete!");

                    aRevisar.removeIf(p-> !p.esValido(2,4, 'b'));

                    trabajo.enviarADistribucion(this.numero,listo);
                    aRevisar.clear();


                }else System.out.println(Thread.currentThread().getName()+" yo superviso!");
            }
        }

        revisionLista.await();

        this.yoReviso=false;
        this.enProceso=false;

        revisionLista.await(); //Evita que el hilo que tengo CPU entre de nuevo a tomar Caja
    }

}
