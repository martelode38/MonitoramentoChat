# Monitoramento de Mensagens de um Chat

Projeto Final de Programação Paralela e Distribuída.

- `Usuario`: chat com interface, conversa pelo Espião usando Sockets (porta 5555).
- `Espiao`: recebe e repassa as mensagens; se achar uma palavra suspeita, publica no MOM via RMI.
- `MOM`: guarda as mensagens no tópico `suspeitas` e avisa os assinantes (RMI, porta 1099).
- `Mediador`: assina o tópico e mostra as notificações na tela.

Requisito: Java 11 ou mais novo.

## Compilar e gerar o .jar

```
javac --release 11 -d bin src/*.java
jar cf MonitoramentoChat.jar -C bin .
```

## Executar (cada um em um terminal, nesta ordem)

```
java -cp MonitoramentoChat.jar MOM
java -cp MonitoramentoChat.jar Mediador
java -cp MonitoramentoChat.jar Espiao
java -cp MonitoramentoChat.jar Usuario Ana
java -cp MonitoramentoChat.jar Usuario Bruno
```

As palavras suspeitas são digitadas no campo do topo da janela do Espião, separadas por vírgula.

## Em máquinas diferentes

Passe o endereço da outra máquina como argumento:

```
java -Djava.rmi.server.hostname=IP_DO_MOM -cp MonitoramentoChat.jar MOM
java -Djava.rmi.server.hostname=IP_DO_MEDIADOR -cp MonitoramentoChat.jar Mediador IP_DO_MOM
java -cp MonitoramentoChat.jar Espiao IP_DO_MOM
java -cp MonitoramentoChat.jar Usuario Ana IP_DO_ESPIAO
```
