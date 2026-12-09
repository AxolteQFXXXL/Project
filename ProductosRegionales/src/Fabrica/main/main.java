/*
Projecto TPO PC Fabrica de Productos Regionales
@author: Axel Lozano 
@key: fai-5199
 */

import java.util.concurrent.Exchanger;

import Control.Estacion;
import Control.Fabrica;
import hilitos.Envasador;
import hilitos.Inspector;
import hilitos.Operario;
import hilitos.Tecnico;
import materias.Bandeja;

public class main {
    //aqui se hace el main? vamos
    //crear clases
    void main(){
        Exchanger<Bandeja> cambio = new Exchanger<>();
        Fabrica fabrica = new Fabrica(3);
        Inspector [] inspectores = new Inspector[2];
        Operario [] operantes = new Operario[5];
        Envasador [] envasante = new Envasador[5];
        Thread [] hilos = new Thread[12];
        byte pos=0, a;
        inspectores[0] = new Inspector(cambio, fabrica, 6, 'a');
        inspectores[1] = new Inspector(cambio, fabrica, 6, 'b');

        for(a = 0; a<inspectores.length; a++) {
            hilos[pos] = new Thread(inspectores[a], "Inspector "+a);
            pos++;
        }
        
        for(a = 0; a<operantes.length; a++){
            operantes[a] = new Operario(fabrica, 6);
            hilos[pos] = new Thread(operantes[a], "Operario "+a);
            pos++;
        }

        for(a=0; a<envasante.length; a++){
            if(a%2==0) envasante[a] = new Envasador(fabrica, 6,'a');
            else envasante[a] = new Envasador(fabrica, 6, 'b');
            hilos[pos]=new Thread(envasante[a], "envasante "+a);
            pos++;
        }

        crearEstaciones(fabrica, 1, 2);
        for(Thread t: hilos) t.start();

    }

     //  DEBERIA ESTAR EN EL MAIN!!!!
    private void crearEstaciones(Fabrica fabric,int cant, int cantEmp){
        Tecnico [] tecnicos = new Tecnico[cantEmp];
        Thread [] hilosT = new Thread[cantEmp];
        int i;
        int a;

        for(i = 0; i<cant; i++){
            Estacion central = new Estacion(fabric,cantEmp,i);
            for(a=0; a<cantEmp; a++){
                tecnicos[a] = new Tecnico(central);
                hilosT[a] = new Thread(tecnicos[a], "Tecnico:"+a+"-"+i);
                hilosT[a].start();
            }
        }
    }
}
