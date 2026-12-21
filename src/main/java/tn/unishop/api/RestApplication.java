package tn.unishop.api;

import jakarta.ws.rs.core.Application;

import java.util.HashSet;
import java.util.Set;

public class RestApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();

        classes.add(ProduitResource.class);
        classes.add(CommandeResource.class);

        return classes;
    }
}