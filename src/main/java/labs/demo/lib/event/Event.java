package labs.demo.lib.event;

/** Evento lido do stream PAY. source e id vêm de ce-source e ce-id: o par detecta repetição. */
public record Event(String source, String id, Object body) {}
