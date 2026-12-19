package rw.ac.smartqueue.service;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Map;
import rw.ac.smartqueue.exception.DuplicateRecordException;
import rw.ac.smartqueue.exception.InvalidTicketStateException;
import rw.ac.smartqueue.exception.QueueFullException;
import rw.ac.smartqueue.exception.ValidationException;
import rw.ac.smartqueue.model.TicketStatus;
import rw.ac.smartqueue.model.Tickets;

public interface TicketService extends Remote {

    // ---------- issuing and the queue (staff) ----------
    Tickets addTickets(Tickets ticketObj)
            throws RemoteException, ValidationException, QueueFullException, DuplicateRecordException;

    // returns the next waiting ticket for this counter, or null if the queue is empty
    Tickets callNext(int branchId, int counterId)
            throws RemoteException, InvalidTicketStateException;

    Tickets startServing(int ticketId) throws RemoteException, InvalidTicketStateException;

    Tickets completeTickets(int ticketId) throws RemoteException, InvalidTicketStateException;

    Tickets cancelTickets(int ticketId) throws RemoteException, InvalidTicketStateException;

    // ---------- basic CRUD and search ----------
    Tickets updateTickets(Tickets ticketObj) throws RemoteException;

    Tickets deleteTickets(Tickets ticketObj) throws RemoteException;

    Tickets findById(int id) throws RemoteException;

    List<Tickets> findAll() throws RemoteException;

    List<Tickets> findByBranchAndStatus(int branchId, TicketStatus status) throws RemoteException;

    List<Tickets> search(String keyword) throws RemoteException;

    // ---------- customer side ----------
    // only the tickets of one customer, matched by phone
    List<Tickets> findByPhone(String phone) throws RemoteException;

    // a customer can cancel only his or her own ticket
    Tickets cancelOwnTicket(int ticketId, String phone)
            throws RemoteException, InvalidTicketStateException;

    // position in the queue and estimated waiting time for one customer's ticket
    Map<String, Long> queueStatus(int ticketId, String phone)
            throws RemoteException, InvalidTicketStateException;

    // how many people are waiting at a branch and how many places are left
    Map<String, Long> branchQueueInfo(int branchId) throws RemoteException;
}