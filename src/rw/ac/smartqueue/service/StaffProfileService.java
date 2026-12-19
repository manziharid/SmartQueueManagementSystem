package rw.ac.smartqueue.service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import rw.ac.smartqueue.model.StaffProfiles;

public interface StaffProfileService extends Remote {

    StaffProfiles addStaffProfiles(StaffProfiles staffObj) throws RemoteException;
    StaffProfiles updateStaffProfiles(StaffProfiles staffObj) throws RemoteException;
    StaffProfiles deleteStaffProfiles(StaffProfiles staffObj) throws RemoteException;
    StaffProfiles findById(int id) throws RemoteException;
    List<StaffProfiles> findAll() throws RemoteException;
}