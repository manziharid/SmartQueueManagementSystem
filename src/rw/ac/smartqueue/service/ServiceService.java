package rw.ac.smartqueue.service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import rw.ac.smartqueue.exception.DuplicateRecordException;
import rw.ac.smartqueue.exception.ValidationException;
import rw.ac.smartqueue.model.Services;

public interface ServiceService extends Remote {

    Services addServices(Services serviceObj)
            throws RemoteException, ValidationException, DuplicateRecordException;

    Services updateServices(Services serviceObj)
            throws RemoteException, ValidationException, DuplicateRecordException;

    Services deleteServices(Services serviceObj) throws RemoteException;

    Services findById(int id) throws RemoteException;

    List<Services> findAll() throws RemoteException;

    Services findByCode(String code) throws RemoteException;
}