package materias;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.Random;

import materias.porciones.Porcion;

public class Bandeja {
    private Random ram = new Random();
    private ArrayList<Porcion> contenido;
    private int cantPorciones;
    
    public Bandeja(int cant){
        this.contenido=new ArrayList<Porcion>(cant);
        this.cantPorciones=cant;
        this.crearContenido(cant);
    }

    /*
     * Se inspeccionan las porciones y se descartan las que no cumplan con los requisitos
     * necesarios.
     */
    public synchronized String inspeccionar(int valor, char tipo) {
        Iterator<Porcion> iterador = contenido.iterator();
        String datos="en lote N:"+(valor+1);
        int i = 1;

        while(iterador.hasNext()){
            Porcion p = iterador.next();
            if(tipo =='a'){
                if(p.pesoEntre(1,3) && p.proporcionEntre(4, 8)){
                    datos+=p.toString1(i);
                }else {
                    iterador.remove();
                    cantPorciones--;
                }
            }else{
                if(p.buenEstado() && p.getCalidad()){
                    datos+=p.toString2(i);
                }else {
                    iterador.remove();
                    cantPorciones--;
                }
            }
        }
        /* 
        for(Porcion p: contenido ){
            if(tipo =='a'){
                if(p.pesoEntre(1,3) && p.proporcionEntre(4, 8)){
                    datos+=p.toString1(i);
                }else {
                    contenido.remove(p);
                    cantPorciones--;
                }
            }else{
                if(p.buenEstado() && p.getCalidad()){
                    datos+=p.toString2(i);
                }else {
                    contenido.remove(p);
                    cantPorciones--;
                }
            }
        }
            */
        
        return datos;
    }

    public ArrayList<Porcion> getContenido(){return this.contenido;}

    public void disminuirPorcion() {
       cantPorciones--;
    }

    private void crearContenido(int valor){
        for(int a = 0; a<valor; a++){
            char unEstado = (char)('a' + ram.nextInt(3));
            Porcion porcion = new Porcion(ram.nextInt(0,4),
            ram.nextInt(3, 9), unEstado);
            contenido.add(porcion);
        }
        //para dar aleatoriedad
        Collections.shuffle(contenido);
    }
    
}
