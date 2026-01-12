package br.ifs.edu.cads.api.hotel.entity;

import br.ifs.edu.cads.api.hotel.enumeration.FormaPagamento;
import br.ifs.edu.cads.api.hotel.enumeration.StatusReserva;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany
    @JoinTable(name = "reserva_quarto",
    joinColumns = @JoinColumn(name = "reservaId"),
    inverseJoinColumns = @JoinColumn(name = "quartoId"))
    private Set<Quarto> reservaQuarto = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hospede_id")
    private Hospede hospede;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "funcionario_id", nullable = true)
    private Funcionario funcionario;

    @Column(name = "data_entrada")
    private LocalDate dataInicio;

    @Column(name = "data_saida")
    private LocalDate dataFim;

    @Column(name = "data_check_in")
    private LocalDate dataCheckin;

    @Column(name = "data_check_out")
    private LocalDate dataCheckout;

    @Column(name = "diaria")
    private float valorDiaria;

    @Enumerated(EnumType.STRING)
    private FormaPagamento pagamento;

    @Enumerated(EnumType.STRING)
    private StatusReserva status;

    @OneToOne(mappedBy = "reserva", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private Cancelamento cancelamento;

    public Reserva() {
    }

    public Reserva(Long id, LocalDate dataInicio, LocalDate dataFim, float valorDiaria, Set<Quarto> reservaQuarto, Hospede hospede, FormaPagamento pagamento) {
        this.id = id;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.valorDiaria = valorDiaria;
        this.reservaQuarto = reservaQuarto;
        this.hospede = hospede;
        this.pagamento = pagamento;
        this.status = StatusReserva.RESERVADO;
        this.funcionario = null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Set<Quarto> getReservaQuarto() {
        return reservaQuarto;
    }

    public void setReservaQuarto(Set<Quarto> reservaQuarto) {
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

    public LocalDate getDataCheckin() {
        return dataCheckin;
    }

    public void setDataCheckin(LocalDate dataCheckin) {
        this.dataCheckin = dataCheckin;
    }

    public LocalDate getDataCheckout() {
        return dataCheckout;
    }

    public void setDataCheckout(LocalDate dataCheckout) {
        this.dataCheckout = dataCheckout;
    }

    public float getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(float valorDiaria) {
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

    public Cancelamento getCancelamento() {
        return cancelamento;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Reserva)) return false;
        Reserva reserva = (Reserva) o;
        return id != null && id.equals(reserva.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
