package org.example;

public class Resource {
    private static Resource instance = null;

    private Resource(){

    }

    public static Resource  getInstance(){
        if(instance==null){
            instance = new Resource();
            return instance;
        }
        return instance;
    }
}
