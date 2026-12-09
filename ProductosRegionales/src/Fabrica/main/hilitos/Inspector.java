package hilitos;

import java.util.ArrayList;
import java.util.concurrent.Exchanger;

import Control.Fabrica;
import materias.Bandeja;
import materias.porciones.Porcion;

public class Inspector implements Runnable {
    private Exchanger<Bandeja> intercambio;
    private Fabrica miTrabajo;
    private Bandeja[]unaBandeja = new Bandeja[1];
    private int cantLotes;
    private int loteActual = 0;
    private String datosDePorciones="";
    private char tipo;

    /*
     * Recibe una fabrica y su tipo de inspector
     * --tipo = a v b--
     */
    public Inspector(Exchanger<Bandeja> cambio, Fabrica f, int lotes, char type){
        this.intercambio=cambio;
        this.miTrabajo=f;
        this.cantLotes=lotes;
        this.tipo=type; 
    }
    
    /*
     * segun el tipo de inspector que sea, revisa el contenido de la bandeja.
     * si encuentra buena porcion, then la anota en su contenido.
     * sino lo elimina y las cantPorciones disminuyen ya que no pueden pasar.
     */
    public void inspeccionar(){
        datosDePorciones+= unaBandeja[0].inspeccionar(loteActual, tipo);
    }

    public String getNotas(){return datosDePorciones;}



    /*
     * Nuestro Inspector toma su bandeja del trabaje para inspeccionarla.
     * Toma su debido tiempo para inspeccionar como se debe.
     * Luego devuelve la bandeja para que se pueda poner en produccion.
     */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try{
            while(loteActual<cantLotes){
                miTrabajo.tomarBandeja(unaBandeja);
                System.out.println(name+" tomo la bandeja "+(loteActual+1));
                Thread.sleep(600);
                
                for(byte v = 0; v<2; v++){
                    this.datosDePorciones+=unaBandeja[0].inspeccionar(loteActual, tipo)+"\n";
                    Thread.sleep(1300);
                    
                    unaBandeja[0]=intercambio.exchange(unaBandeja[0]);
                    System.out.println(name+" intercambio bandeja ");
                }
                
                Thread.sleep(400);
                miTrabajo.enviarBandejaAProduccion(unaBandeja[0].getContenido());
                
                System.out.println(name+" ha entregado bandeja. ");
                loteActual++;
                Thread.sleep(400);
            }
            if(tipo =='a') System.out.println(datosDePorciones);
            System.out.println(name+" ha terminado la jornada...");
        }catch(InterruptedException e){e.printStackTrace();}
    }

    
    
}
