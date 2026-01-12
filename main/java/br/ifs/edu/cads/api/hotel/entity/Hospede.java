package br.ifs.edu.cads.api.hotel.entity;

import br.ifs.edu.cads.api.hotel.enumeration.PapelUsuario;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "Hospedes")
public class Hospede extends Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long hospedeId;

    @ManyToOne
    @JoinColumn(name = "cidade")
    private Cidade cidade;

    @ManyToOne
    @JoinColumn(name = "estado")
    private Estado estado;

    @OneToOne(optional = true, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "usuario_id", nullable = true, unique = true)
    private Usuario usuario;

    public Hospede() {
    }

    public Hospede(String nome, String cpf, LocalDate dataNascimento, String telefone, Long hospedeId, Cidade cidade, Estado estado, Usuario usuario) {
        super(nome, cpf, dataNascimento, telefone);
        this.hospedeId = hospedeId;
        this.cidade = cidade;
        this.estado = estado;
        this.usuario = usuario;
    }

    public Long getHospedeId() {
        return hospedeId;
    }

    public void setHospedeId(Long hospedeId) {
        this.hospedeId = hospedeId;
    }

    public Cidade getCidade() {
        return cidade;
    }

    public void setCidade(Cidade cidade) {
        this.cidade = cidade;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        if (usuario == null){
            this.usuario = null;
            return;
        }

        if (usuario.getPapel() != PapelUsuario.HOSPEDE){
            throw new IllegalArgumentException("Usuário não é do tipo HOSPEDE!");
        }

        this.usuario = usuario;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;

        Hospede hospede = (Hospede) o;
        return hospedeId != null && hospedeId.equals(hospede.hospedeId);
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + hospedeId.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Hospede{" +
                super.toString() +
                "hospede id=" + hospedeId +
                ", cidade=" + cidade.getNome() +
                ", estado=" + estado.getSigla() +
                ", usuario=" + (usuario != null ? usuario.getId() : "Sem usuário") +
                "} ";
    }
}
