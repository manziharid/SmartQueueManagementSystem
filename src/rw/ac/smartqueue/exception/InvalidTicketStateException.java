/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package rw.ac.smartqueue.exception;

public class InvalidTicketStateException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidTicketStateException(String message) {
        super(message);
    }
}