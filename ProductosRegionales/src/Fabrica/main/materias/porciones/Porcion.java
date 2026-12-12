package materias.porciones;

public class Porcion {
    private int peso;
    private char estado;
    private int proporcion;

    public Porcion(int p, int pp, char state){
        this.peso=p;
        this.proporcion=pp;
        this.estado=state;
    }

    public boolean pesoEntre(int a, int b){
        return (peso >= a && peso<=b) ? true: false;
    }

    public boolean getCalidad(){return true;}

    /* 
     * caracteres == 'a, b' significa bueno, excelente.
     * caracteres == 'c' significa malo.
     */
    public boolean buenEstado(){
        return (estado == 'a' || estado == 'b') ? true: false;
    }

    public boolean proporcionEntre(int a, int b){
        return (proporcion >= a && proporcion<=b) ? true: false;
    }

    public int getPeso(){return peso;}
    public int getProporcion(){return proporcion;}

    public String toString1(int i){return "Porcion N:"+i+"; Peso:"+this.peso+"; Proporcion:"+this.proporcion+".\n";}
    public String toString2(int i){return "Porcion N:"+i+"; En estado:"+this.estado+"; Con calidad:"+true+".\n";}
}
