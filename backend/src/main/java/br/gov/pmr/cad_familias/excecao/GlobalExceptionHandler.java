package br.gov.pmr.cad_familias.excecao;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Regra de negócio/validação: devolve 400 com a mensagem, para a tela mostrar o motivo
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException exception) {
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                "Requisição inválida",
                exception.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    // Conflito com dado já cadastrado (ex.: CPF duplicado), sem expor a mensagem do banco
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException exception) {
        String causa = exception.getMostSpecificCause().getMessage();
        String mensagem = causa != null && causa.contains("uq_pessoa_cpf")
                ? "Já existe uma pessoa cadastrada com este CPF."
                : "Registro em conflito com dados já cadastrados.";
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.CONFLICT.value(),
                "Conflito de dados",
                mensagem
        );
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(errorResponse);
    }

    @ExceptionHandler(UsuarioOuSenhaInvalidoException.class)
    public ResponseEntity<ErrorResponse> handleUsuarioOuSenhaInvalido(UsuarioOuSenhaInvalidoException exception){
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                "Acesso não autorizado",
                exception.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(errorResponse);
    }

    @ExceptionHandler(FamiliaNaoEncontradaException.class)
    public ResponseEntity<ErrorResponse> handlerFamiliaNaoEncontrada(FamiliaNaoEncontradaException exception){
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.FOUND.value(),
                "Família não encontrada.",
                exception.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .body(errorResponse);
    }
    @ExceptionHandler(TecnicoNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handlerTecnicoNaoEncontrada(TecnicoNaoEncontradoException exception){
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.FOUND.value(),
                "Técnico não encontrado.",
                exception.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .body(errorResponse);
    }
    @ExceptionHandler(EquipamentoNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handlerEquipamentoNaoEncontrado(EquipamentoNaoEncontradoException exception){
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.FOUND.value(),
                "Equipamento não encontrado.",
                exception.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .body(errorResponse);
    }
    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<ErrorResponse> handlerUsuarioNaoEncontrado(UsuarioNaoEncontradoException exception){
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.FOUND.value(),
                "Usuário não encontrado.",
                exception.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .body(errorResponse);
    }
    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ErrorResponse> handlerTokenInvalido(TokenInvalidoException exception){
        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.FOUND.value(),
                "Token inválido.",
                exception.getMessage()
        );
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .body(errorResponse);
    }
}

