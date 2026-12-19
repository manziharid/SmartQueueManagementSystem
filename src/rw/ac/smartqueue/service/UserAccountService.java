package rw.ac.smartqueue.service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import rw.ac.smartqueue.exception.AuthenticationException;
import rw.ac.smartqueue.exception.DuplicateRecordException;
import rw.ac.smartqueue.exception.ValidationException;
import rw.ac.smartqueue.model.UserAccounts;

public interface UserAccountService extends Remote {

        // step 1: checks username and password, then sends the OTP. Returns the masked email
    String login(String username, String password)
            throws RemoteException, AuthenticationException;

    // step 2: checks the OTP and returns the logged-in user
    UserAccounts verifyOtp(String username, String otp)
            throws RemoteException, AuthenticationException;

    // the passwordHash field carries the plain password here, the server hashes it
    UserAccounts addUserAccounts(UserAccounts userObj)
            throws RemoteException, ValidationException, DuplicateRecordException;

    UserAccounts updateUserAccounts(UserAccounts userObj) throws RemoteException;

    UserAccounts deleteUserAccounts(UserAccounts userObj) throws RemoteException;

    UserAccounts findById(int id) throws RemoteException;

    List<UserAccounts> findAll() throws RemoteException;

    UserAccounts findByUsername(String username) throws RemoteException;
        // public sign-up: the server always creates a CUSTOMER account
    UserAccounts registerCustomer(String fullName, String phone, String username,
            String email, String password)
            throws RemoteException, ValidationException, DuplicateRecordException;
}