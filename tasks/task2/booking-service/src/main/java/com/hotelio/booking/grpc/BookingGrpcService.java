package com.hotelio.booking.grpc;

import com.hotelio.booking.entity.Booking;
import com.hotelio.booking.service.BookingApplicationService;
import com.hotelio.proto.booking.*;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;

@Component
public class BookingGrpcService
        extends BookingServiceGrpc.BookingServiceImplBase {

    private final BookingApplicationService bookingService;

    public BookingGrpcService(
            BookingApplicationService bookingService) {
        this.bookingService = bookingService;
    }

    @Override
    public void createBooking(
            BookingRequest request,
            StreamObserver<BookingResponse> responseObserver) {

        try {
            String promoCode = request.getPromoCode().isBlank()
                    ? null
                    : request.getPromoCode();

            Booking booking = bookingService.createBooking(
                    request.getUserId(),
                    request.getHotelId(),
                    promoCode
            );

            responseObserver.onNext(toResponse(booking));
            responseObserver.onCompleted();

        } catch (IllegalArgumentException e) {
            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );

        } catch (RestClientException e) {
            responseObserver.onError(
                    Status.UNAVAILABLE
                            .withDescription("Monolith API is unavailable")
                            .withCause(e)
                            .asRuntimeException()
            );

        } catch (RuntimeException e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Booking service error")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    @Override
    public void listBookings(
            BookingListRequest request,
            StreamObserver<BookingListResponse> responseObserver) {

        try {
            String userId = request.getUserId().isBlank()
                    ? null
                    : request.getUserId();

            BookingListResponse response =
                    BookingListResponse.newBuilder()
                            .addAllBookings(
                                    bookingService.listBookings(userId)
                                            .stream()
                                            .map(this::toResponse)
                                            .toList()
                            )
                            .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (RuntimeException e) {
            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Failed to list bookings")
                            .withCause(e)
                            .asRuntimeException()
            );
        }
    }

    private BookingResponse toResponse(Booking booking) {
        return BookingResponse.newBuilder()
                .setId(String.valueOf(booking.getId()))
                .setUserId(booking.getUserId())
                .setHotelId(booking.getHotelId())
                .setPromoCode(
                        booking.getPromoCode() == null
                                ? ""
                                : booking.getPromoCode())
                .setDiscountPercent(
                        booking.getDiscountPercent() == null
                                ? 0.0
                                : booking.getDiscountPercent())
                .setPrice(booking.getPrice())
                .setCreatedAt(booking.getCreatedAt().toString())
                .build();
    }
}