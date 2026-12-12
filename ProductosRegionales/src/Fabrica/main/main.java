/*
Projecto TPO PC Fabrica de Productos Regionales
@author: Axel Lozano 
@key: fai-5199
 */

import java.util.concurrent.Exchanger;
import static java.lang.IO.*;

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
        int valor = Integer.parseInt(readln("Ingresar Cant de lotes de la fabrica: "));
        int cantIns = Integer.parseInt(readln("Ingresar cant de Inspector/es de bandejas: (2 o mas par) "));
        int lotesIns = Integer.parseInt(readln("Ingresar lotes para el/los Inspector/es de bandejas: "));
        int cantOpe = Integer.parseInt(readln("Ingresar Cant de Operario/s de la fabrica: "));
        int lotesOpe = Integer.parseInt(readln("Ingresar lotes para el/los Operario/s: "));
        int cantEnv = Integer.parseInt(readln("Ingresar Cant de Envasador/es para la fabrica: "));
        int cantEst = Integer.parseInt(readln("Ingresar Cant de Estaciones de revision:"));
        int cantRev = Integer.parseInt(readln("Ingresar Cant de Tecnicos para cada estacion: "));


        System.out.println("\n ~~~~COMIENZA~~~~");
        Exchanger<Bandeja> cambio = new Exchanger<>();
        Fabrica fabrica = new Fabrica(valor);
        Thread [] hilos = new Thread[cantIns+cantOpe+cantEnv];
        byte pos=0, a;

        for(a = 0; a<cantIns; a++) {
            if(a%2==0)hilos[pos] = new Thread(new Inspector(cambio, fabrica, lotesIns, 'a' ), "Inspector "+a);
            else hilos[pos] = new Thread(new Inspector(cambio, fabrica, lotesIns, 'b' ), "Inspector "+a);

            pos++;
        }
        
        for(a = 0; a<cantOpe; a++){
            hilos[pos] = new Thread(new Operario(fabrica, lotesOpe), "Operario "+a);
            pos++;
        }

        for(a = 0; a<cantEnv; a++) {
            if(a%2==0)hilos[pos] = new Thread(new Envasador(fabrica, 'a'), "Envasador "+a);
            else hilos[pos] = new Thread(new Envasador(fabrica, 'b' ), "Envasador "+a);

            pos++;
        }

        for(Thread t: hilos) t.start();
        crearEstaciones(fabrica, cantEst, cantRev);


    }

     //  Se crea una estacion para cada camada de Tecnicos!!!!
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
