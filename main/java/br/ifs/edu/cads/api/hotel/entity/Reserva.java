package br.ifs.edu.cads.api.hotel.entity;

import br.ifs.edu.cads.api.hotel.entity.acessories.ReservaConvidado;
import br.ifs.edu.cads.api.hotel.entity.acessories.ReservaQuarto;
import br.ifs.edu.cads.api.hotel.enumeration.FormaPagamento;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToMany(mappedBy = "reserva", cascade = CascadeType.ALL)
    private List<ReservaQuarto> reservaQuarto = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "hospede_id")
    private Hospede hospede;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "funcionario_id")
    private Funcionario funcionario;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    @Column(name = "data_checkin")
    private LocalDateTime dataCheckin;

    @Column(name = "data_checkout")
    private LocalDateTime dataCheckout;

    @Column(name = "data_reserva")
    private LocalDate dataReserva;

    @Column(name = "diaria")
    private BigDecimal valorDiaria;

    @Enumerated(EnumType.STRING)
    private FormaPagamento pagamento;

    @Enumerated(EnumType.STRING)
    private StatusReserva status;

    @Column(name = "multa")
    private BigDecimal multa;

    @OneToOne(mappedBy = "reserva", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private Cancelamento cancelamento;

    @OneToMany(mappedBy = "reserva", cascade = CascadeType.ALL)
    private List<ReservaConvidado> reservaConvidado;

    public Reserva() {
    }

    public Reserva(Long id, LocalDate dataInicio, LocalDate dataFim, List<ReservaQuarto> reservaQuarto, Hospede hospede, FormaPagamento pagamento) {
        this.id = id;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.reservaQuarto= reservaQuarto;
        this.hospede = hospede;
        this.pagamento = pagamento;
        this.status = StatusReserva.RESERVADO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<ReservaQuarto> getReservaQuarto() {
        return reservaQuarto;
    }

    public void setReservaQuarto(List<ReservaQuarto> reservaQuarto) {
        this.reservaQuarto = reservaQuarto;
    }

    public Hospede getHospede() {
        return hospede;
    }

    public void setHospede(Hospede hospede) {
        this.hospede = hospede;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public LocalDateTime getDataCheckin() {
        return dataCheckin;
    }

    public void setDataCheckin(LocalDateTime dataCheckin) {
        this.dataCheckin = dataCheckin;
    }

    public LocalDateTime getDataCheckout() {
        return dataCheckout;
    }

    public void setDataCheckout(LocalDateTime dataCheckout) {
        this.dataCheckout = dataCheckout;
    }

    public LocalDate getDataReserva() {
        return dataReserva;
    }

    public void setDataReserva(LocalDate dataReserva) {
        this.dataReserva = dataReserva;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(BigDecimal valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    public FormaPagamento getPagamento() {
        return pagamento;
    }

    public void setPagamento(FormaPagamento pagamento) {
        this.pagamento = pagamento;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setStatus(StatusReserva status) {
        this.status = status;
    }


    public BigDecimal getMulta() {
        return multa;
    }

    public void setMulta(BigDecimal multa) {
        this.multa = multa;
    }

    public Cancelamento getCancelamento() {
        return cancelamento;
    }

    public List<ReservaConvidado> getReservaConvidado() {
        return reservaConvidado;
    }

    public void setReservaConvidado(List<ReservaConvidado> reservaConvidado) {
        this.reservaConvidado = reservaConvidado;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        Reserva reserva = (Reserva) o;
        return id.equals(reserva.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Reserva{" +
                "id=" + id +
                ", reservaQuarto=" + reservaQuarto +
                ", hospede=" + hospede.getNome() +
                ", convidados=" + reservaConvidado.stream().map(rc -> rc.getConvidado().getNome()).toList() +
                ", funcionario=" + funcionario.getNome() +
                ", dataInicio=" + dataInicio +
                ", dataFim=" + dataFim +
                ", dataCheckin=" + dataCheckin +
                ", dataCheckout=" + dataCheckout +
                ", dataReserva=" + dataReserva +
                ", valorDiaria=" + valorDiaria +
                ", pagamento=" + pagamento +
                ", status=" + status +
                ", multa=" + multa +
                ", cancelamento=" + cancelamento +
                '}';
    }
}
