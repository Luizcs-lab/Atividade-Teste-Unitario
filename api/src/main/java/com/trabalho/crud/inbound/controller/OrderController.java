package com.trabalho.crud.inbound.controller;

import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trabalho.crud.core.dto.OrderRequestDto;
import com.trabalho.crud.core.dto.OrderResponseDto;
import com.trabalho.crud.core.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/orders")
@Tag(name = "Orders", description = "Operações de criação e consulta de pedidos")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @Operation(summary = "Cria e processa um pedido", description = "Executa validações, reserva de estoque, precificação e pagamento. Pode gerar erro didático com SKU 'FAIL-DB'.",
        responses = {
            @ApiResponse(responseCode = "201", description = "Pedido criado",
                content = @Content(schema = @Schema(implementation = OrderResponseDto.class))),
            @ApiResponse(responseCode = "422", description = "Erro de negócio"),
            @ApiResponse(responseCode = "500", description = "Erro interno / Stack trace didático")
        }
    )
    public ResponseEntity<OrderResponseDto> placeOrder(@RequestBody OrderRequestDto request) {
        OrderResponseDto response = orderService.placeOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta pedido por id")
    public ResponseEntity<OrderResponseDto> getOrder(@PathVariable Long id) {
        Optional<OrderResponseDto> maybe = orderService.getOrder(id);
        return maybe.map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
