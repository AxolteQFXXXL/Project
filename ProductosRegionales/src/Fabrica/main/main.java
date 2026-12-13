/*
Projecto TPO PC Fabrica de Productos Regionales
@author: Axel Lozano 
@key: fai-5199
 */

import java.util.StringTokenizer;
import java.util.concurrent.Exchanger;
import static java.lang.IO.*;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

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
        int [] valores = new int[8];
        cargarArchivo(valores);
        /**
         * [0]  lotes Fabrica
         * [1] cant inspectores
         * [2] lotes inspectores
         * [3] cant operarios
         * [4] lotes operarios
         * [5] cant envasadores
         * [6] cant estaciones
         * [7] cant Tecnicos
         */
        
        readln("presiona alguna tecla para empezar...");
        System.out.println("\n ~~~~COMIENZA~~~~");

        Exchanger<Bandeja> cambio = new Exchanger<>();
        Fabrica fabrica = new Fabrica(valores[0]);
        Thread [] hilos = new Thread[valores[1]+valores[3]+valores[5]];
        byte pos=0, a;

        for(a = 0; a<valores[1]; a++) {
            if(a%2==0)hilos[pos] = new Thread(new Inspector(cambio, fabrica, valores[2], 'a' ), "Inspector "+a);
            else hilos[pos] = new Thread(new Inspector(cambio, fabrica, valores[2], 'b' ), "Inspector "+a);

            pos++;
        }
        
        for(a = 0; a<valores[3]; a++){
            hilos[pos] = new Thread(new Operario(fabrica, valores[4]), "Operario "+a);
            pos++;
        }

        for(a = 0; a<valores[5]; a++) {
            if(a%2==0)hilos[pos] = new Thread(new Envasador(fabrica, 'a'), "Envasador "+a);
            else hilos[pos] = new Thread(new Envasador(fabrica, 'b' ), "Envasador "+a);

            pos++;
        }

        for(Thread t: hilos) t.start();
        crearEstaciones(fabrica, valores[6], valores[7]);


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

    public void cargarArchivo(int[]vals){
        try(FileReader fr = new FileReader("src\\Fabrica\\main\\carga.txt");
            BufferedReader br = new BufferedReader(fr)){
            byte i=0;
            String line;
            while((line = br.readLine())!=null){
                StringTokenizer tk = new StringTokenizer(line, "");

                vals[i] = Integer.parseInt(tk.nextToken());
                i++;
            }

        }catch (IOException io){
            String msg = "Error al leer el archiv: "+io.getMessage();
            System.err.println(msg);
        }
    }
}
