package Control;


import java.util.ArrayList;

import java.util.Random;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import hilitos.Inspector;
import hilitos.Tecnico;
import materias.Bandeja;
import materias.Producto;
import materias.porciones.Porcion;

public class Fabrica {
    private ArrayList<Porcion> ingredientes = new ArrayList<>();
    private ArrayList<Producto> cajaDeEnvasados = new ArrayList<>(10);
    private ArrayList<ArrayList<Producto>> listadoEnvasados = new ArrayList<>(3);
    private BlockingQueue<Producto> cinta = new LinkedBlockingQueue<>(15);
    private final Lock[] etapa = {new ReentrantLock(), new ReentrantLock(), new ReentrantLock()};
    private final Condition masMaterial = etapa[0].newCondition();
    private final Condition [] materialYCinta = {etapa[0].newCondition(), etapa[1].newCondition(), etapa[1].newCondition()};
    private final Condition cajaVacia = etapa[2].newCondition();
    private final Condition listadoDisponible = etapa[2].newCondition();
    //private Random ram = new Random();
    private int loteDelDia;
    private int loteActual=0;
    private int productoIngre=0;
    private int productoEnvasados=0;
    /*
     * materialYCinta[0] se refiere a llamar a operarios para que puedan tomar porciones
     * materialYCinta[1] se refiere a que hay espacio en la cinta
     * materialYCinta[2] se refiere a que hay producto para envasar
     */


    public Fabrica(int lotesDelDia){
        this.loteDelDia = lotesDelDia;
    }

    public void tomarBandeja(Bandeja[] bandejita){
        etapa[0].lock();
        bandejita[0] =(new Bandeja(25));
        etapa[0].unlock();
    }

    public void enviarBandejaAProduccion(ArrayList<Porcion> contenido){
        etapa[0].lock();

        try{

            ingredientes.addAll(contenido);
           // materialYCinta[0].signalAll();


        }
        finally{

            materialYCinta[0].signalAll();
            etapa[0].unlock();
        }
    }

    /**
     * Ingresa el Operario para tomar x cant de porciones de ingredientes
     * @param porcino
     * @param cantATomar
    */
    public void tomarPorcionElaborar(ArrayList<Porcion> porcino, int cantATomar){
        etapa[0].lock();
        try{

            while(ingredientes.isEmpty()) materialYCinta[0].await();
            //porcino[1]=(ingredientes.getFirst());
            byte i = 1;
            while(!ingredientes.isEmpty() && i<=cantATomar) {
                porcino.addFirst(ingredientes.getFirst());
                ingredientes.removeFirst();
                i++;
            }


        }catch(InterruptedException e){e.printStackTrace();}
        finally{
            if(ingredientes.isEmpty()) masMaterial.signal();
            etapa[0].unlock();
        }

    }

    /**
     * Ingresa el Operario para colocar un nuevo producto en la cinta comunicandose con Envasador
     * @param activo
     */
    public void ponerProducto(Producto activo){
        etapa[1].lock();
        try{

            while(cinta.remainingCapacity()==0) materialYCinta[1].await();

            if(activo!=null){
                cinta.add(activo);
                productoIngre++;
                materialYCinta[2].signalAll();
            }


        }catch(InterruptedException e){e.printStackTrace();}

        finally{

            etapa[1].unlock();
        }

    }

    /**
     *
     * @param activito
     * @param miTipo
     */
    public void tomarProducto(Producto[]activito, char miTipo, boolean [] listo){
        etapa[1].lock();
        byte val =1;
        try{

            while((cinta.isEmpty() || cinta.peek().getTipo()!=miTipo) && val>=0) {
                materialYCinta[2].await(9200, TimeUnit.MILLISECONDS);
                val--;
            }
            
            if(productoEnvasados<productoIngre){
                if(!cinta.isEmpty()) activito[0]=cinta.take();
                materialYCinta[1].signal();
            }else listo[0]=true;

        }catch(InterruptedException e){e.printStackTrace();}
        finally{

            materialYCinta[2].signalAll();
            etapa[1].unlock();
        }
    }

    public void ingresarProductoEnvasado(Producto[]envasadito, boolean [] listo){
        etapa[2].lock();
        byte val =1;
         try{
            while(cajaDeEnvasados.size()>=15 && val>=0){
                cajaVacia.await();
                val--;
            }

            if(envasadito[0]!=null){ //ingresa el producto envasado para enviar a rivision
                cajaDeEnvasados.addFirst(envasadito[0]);
                productoEnvasados++;
            }

            if(cajaDeEnvasados.size()==15){ //si la caja de envasados llega a su limite entonces se ingresa a revision para los tecnicos
                listadoEnvasados.addFirst(cajaDeEnvasados);
                cajaDeEnvasados.clear();
                listadoDisponible.signalAll();
            }

            if(productoEnvasados>=productoIngre) listo[0] = true;


        }catch(IllegalStateException st){etapa[2].unlock();}

        catch(InterruptedException e){e.printStackTrace();}
        finally{

            etapa[2].unlock();
        }
    }

    public void tomarEnvasados(ArrayList<Producto> aRevisar){
        etapa[2].lock();
        byte val =1;
        try{

            while(listadoEnvasados.isEmpty() && val >=0){
                listadoDisponible.await(12000, TimeUnit.MILLISECONDS);
                val--;
            }

            if(!listadoEnvasados.isEmpty()) {
                aRevisar.addAll(listadoEnvasados.getFirst());
                listadoEnvasados.removeFirst();
            }
            cajaVacia.signalAll();


        }catch(InterruptedException e){e.printStackTrace();}
        finally{

            etapa[2].unlock();
        }
    }

    public void enviarADistribucion(int valor, byte [] listo){
        etapa[2].lock();

        System.out.println("La entacion:"+valor+" inspecciono y ha enviado lote!");
        this.loteActual++;

        if(loteActual>=loteDelDia){listo[0] = 1;}

        etapa[2].unlock();
    }

}
