package com.kratos.api.ussd;

import java.util.Observable;

public class ObserverObj extends Observable {

    private static ObserverObj instance = new ObserverObj();

    public static ObserverObj getInstance() {
        return instance;
    }

    private ObserverObj() {
    }

    public void updateValue(Object data) {
        synchronized (this) {
            setChanged();
            notifyObservers(data);
            
        }
    }

}
