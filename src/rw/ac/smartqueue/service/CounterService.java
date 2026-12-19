package rw.ac.smartqueue.service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import rw.ac.smartqueue.exception.DuplicateRecordException;
import rw.ac.smartqueue.exception.ValidationException;
import rw.ac.smartqueue.model.Counters;

public interface CounterService extends Remote {

    Counters addCounters(Counters counterObj)
            throws RemoteException, ValidationException, DuplicateRecordException;

    Counters updateCounters(Counters counterObj)
            throws RemoteException, ValidationException, DuplicateRecordException;

    Counters deleteCounters(Counters counterObj) throws RemoteException;

    Counters findById(int id) throws RemoteException;

    List<Counters> findAll() throws RemoteException;

    List<Counters> findByBranch(int branchId) throws RemoteException;
}