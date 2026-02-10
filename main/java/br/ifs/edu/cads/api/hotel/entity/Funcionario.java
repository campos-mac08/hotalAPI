package br.ifs.edu.cads.api.hotel.entity;

import br.ifs.edu.cads.api.hotel.entity.acessories.Pessoa;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "Funcionarios")
public class Funcionario extends Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long funcId;

    @Column(name = "data_admissao", nullable = false)
    private LocalDate dataAdmissao;

    @Column(name = "data_demissao")
    private LocalDate dataDemissao;

    @Column(name = "data_promocao")
    private LocalDate dataPromocao;

    @OneToOne(optional = false)
    @JoinColumn(name = "usuario_id", nullable = false, unique = true)
    private Usuario usuario;

    public Funcionario() {
    }

    public Funcionario(String nome, String cpf, LocalDate dataNascimento, String telefone, Long funcId, LocalDate dataAdmissao, LocalDate dataDemissao, LocalDate dataPromocao, Usuario usuario) {
        super(nome, cpf, dataNascimento, telefone);
        this.funcId = funcId;
        this.dataAdmissao = dataAdmissao;
        this.dataDemissao = dataDemissao;
        this.dataPromocao = dataPromocao;
        this.usuario = usuario;
    }

    public Long getFuncId() {
        return funcId;
    }

    public void setFuncId(Long funcId) {
        this.funcId = funcId;
    }

    public LocalDate getDataAdmissao() {
        return dataAdmissao;
    }

    public void setDataAdmissao(LocalDate dataAdmissao) {
        this.dataAdmissao = dataAdmissao;
    }

    public LocalDate getDataDemissao() {
        return dataDemissao;
    }

    public void setDataDemissao(LocalDate dataDemissao) {
        this.dataDemissao = dataDemissao;
    }

    public LocalDate getDataPromocao() {
        return dataPromocao;
    }

    public void setDataPromocao(LocalDate dataPromocao) {
        this.dataPromocao = dataPromocao;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;

        Funcionario that = (Funcionario) o;
        return funcId.equals(that.funcId);
    }

    @Override
    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + funcId.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Funcionario{"
                + super.toString()+
                "id=" + funcId +
                ", data de admissao=" + dataAdmissao +
                ", data de demissao=" + dataDemissao +
                ", data de romocao=" + dataPromocao +
                ", usuario=" + usuario.getEmail() +
                ", funcao= " + usuario.getPapel() +
                "} ";
    }
}
