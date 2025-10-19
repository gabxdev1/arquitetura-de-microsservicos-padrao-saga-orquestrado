package br.com.gabxdev.config.exception;

import java.io.Serializable;

public record ExceptionDetails(int status, String message) {
}
