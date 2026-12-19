package rw.ac.smartqueue.service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import rw.ac.smartqueue.model.Branches;

public interface BranchService extends Remote {

    Branches addBranches(Branches branchObj) throws RemoteException;
    Branches updateBranches(Branches branchObj) throws RemoteException;
    Branches deleteBranches(Branches branchObj) throws RemoteException;
    Branches findById(int id) throws RemoteException;
    List<Branches> findAll() throws RemoteException;
    List<Branches> searchByName(String keyword) throws RemoteException;
}