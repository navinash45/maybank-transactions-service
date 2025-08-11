package com.maybank.exception;

public class ConcurrentModifiedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

	public ConcurrentModifiedException(String msg) { super(msg); }
}
