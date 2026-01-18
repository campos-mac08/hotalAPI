package br.ifs.edu.cads.api.hotel.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "Cancelamentos")
public class Cancelamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "Motivo", nullable = false, length = 200)
    private String motivo;

    @Column(name = "Data", nullable = false)
    private LocalDate dataCancelamento;

    @OneToOne
    @JoinColumn(name = "reserva_id", nullable = false, unique = true)
    private Reserva reserva;

    public Cancelamento() {
    }

    public Cancelamento(Long id, String motivo, LocalDate dataCancelamento, Reserva reserva) {
        this.id = id;
        this.motivo = motivo;
        this.dataCancelamento = dataCancelamento;
        this.reserva = reserva;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public LocalDate getDataCancelamento() {
        return dataCancelamento;
    }

    public void setDataCancelamento(LocalDate dataCancelamento) {
        this.dataCancelamento = dataCancelamento;
    }

    public Reserva getReserva() {
        return reserva;
    }

    public void setReserva(Reserva reserva) {
        this.reserva = reserva;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        Cancelamento that = (Cancelamento) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Cancelamento{" +
                "hospedeId=" + id +
                ", motivo='" + motivo + '\'' +
                ", dataCancelamento=" + dataCancelamento +
                ", reserva=" + reserva +
                '}';
    }
}
