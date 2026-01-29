package es.dm2e.psp.chatmultihilo.grupo4;

import java.io.Serializable;

public enum ChatPacketType implements Serializable {
    CONNECT,
    PUBLIC_MSG,
    PRIVATE_MSG,
    USER_LIST_REQ,
    USER_LIST_RESP,
    USER_JOINED,
    USER_LEFT,
    ERROR
}
