package com.example.hotelmanagement;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(Booking booking);
    }

    private List<Booking> bookingList;
    private final OnItemClickListener listener;

    public BookingAdapter(List<Booking> bookingList, OnItemClickListener listener) {
        this.bookingList = bookingList != null ? bookingList : new ArrayList<>();
        this.listener = listener;
    }

    public void setBookingList(List<Booking> bookingList) {
        this.bookingList = bookingList != null ? bookingList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        holder.bind(booking, listener);
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        private final TextView textViewClientName;
        private final TextView textViewStatus;
        private final TextView textViewRoomDetails;
        private final TextView textViewDates;
        private final TextView textViewPrice;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewClientName = itemView.findViewById(R.id.textViewClientName);
            textViewStatus = itemView.findViewById(R.id.textViewStatus);
            textViewRoomDetails = itemView.findViewById(R.id.textViewRoomDetails);
            textViewDates = itemView.findViewById(R.id.textViewDates);
            textViewPrice = itemView.findViewById(R.id.textViewPrice);
        }

        public void bind(final Booking booking, final OnItemClickListener listener) {
            textViewClientName.setText(booking.getClientName());
            textViewStatus.setText(booking.getStatus());

            String roomDetails = String.format(Locale.getDefault(), "%s - Room #%s",
                    booking.getRoomType(), booking.getRoomNumber());
            textViewRoomDetails.setText(roomDetails);

            String datesStr = String.format(Locale.getDefault(), "Check-in: %s (%d night%s)",
                    booking.getCheckInDate(), booking.getNights(), booking.getNights() > 1 ? "s" : "");
            textViewDates.setText(datesStr);

            double totalPrice = booking.getPricePerNight() * booking.getNights();
            String priceStr = String.format(Locale.getDefault(), "$%.2f total", totalPrice);
            textViewPrice.setText(priceStr);

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(booking);
                }
            });
        }
    }
}
