package org.types;

public class Pair<A, B>{
    private A first;
    private B second;

    public Pair(A first, B second){
        this.first = first;
        this.second = second;
    }

    public A get_first() { return first; }
    public B get_second() { return second; }

}
