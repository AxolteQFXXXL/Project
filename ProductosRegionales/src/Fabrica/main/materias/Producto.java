package materias;

public class Producto {
    private int peso;
    private char tipo; //a = dulce ; b = conserva
    private char aspecto; //b = bueno/excelente ; c = malo, se descarta;
    private boolean buenSellado; //true siempre

    public Producto(int p, char t, char a){
        this.peso=p; this.tipo=t; this.aspecto=a;
    }

    public boolean esValido(int r1 , int r2, char aspect){
        return (peso >= r1 && peso<=r2 && this.aspecto == 'b' && buenSellado) ? true : false;
    }

    public void setSellado(boolean val){this.buenSellado=val;}

    public char getTipo(){return tipo;}
    
}
