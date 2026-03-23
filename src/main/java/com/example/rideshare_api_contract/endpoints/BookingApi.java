package com.example.rideshare_api_contract.endpoints;

import com.example.rideshare_api_contract.config.RideShareApiContract;
import com.example.rideshare_api_contract.dto.BookingRequest;
import com.example.rideshare_api_contract.dto.BookingResponse;
import com.example.rideshare_api_contract.dto.BookingStatus;
import com.example.rideshare_api_contract.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Контракт API для управления бронированиями.
 * Реализующий контроллер в сервисе должен имплементировать этот интерфейс.
 */
@Tag(name = "bookings", description = "Управления бронированиями поездок")
@RequestMapping(
        value = "/api/bookings",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public interface BookingApi {
    @Operation(
            summary = "Забронировать место",
            description = "Пассажир создает запрос на бронирование. Статус по умолчанию — PENDING.",
            security = @SecurityRequirement(name = RideShareApiContract.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "201", description = "Заявка создана")
    @ApiResponse(responseCode = "400", description = "Ошибка валидации или нет свободных мест")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    ResponseEntity<EntityModel<BookingResponse>> createBooking(@Valid @RequestBody BookingRequest request);

    @Operation(
            summary = "Изменить статус бронирования",
            description = "Водитель подтверждает (CONFIRMED) или отклоняет (REJECTED) заявку. " +
                    "Пассажир может отменить свою заявку (CANCELLED).",
            security = @SecurityRequirement(name = RideShareApiContract.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Статус успешно обновлен")
    @ApiResponse(responseCode = "404", description = "Бронирование не найдено")
    @PatchMapping("/{id}/status")
    EntityModel<BookingResponse> updateBookingStatus(
            @Parameter(description = "ID бронирования", required = true) @PathVariable Long id,
            @Parameter(description = "Новый статус", required = true) @RequestParam BookingStatus status
    );

    @Operation(
            summary = "Получить детали бронирования",
            security = @SecurityRequirement(name = RideShareApiContract.SECURITY_SCHEME_BEARER)
    )
    @ApiResponse(responseCode = "200", description = "Заявка найдена")
    @ApiResponse(responseCode = "404", description = "Заявка не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @GetMapping("/{id}")
    EntityModel<BookingResponse> getBookingById(@PathVariable Long id);
}
