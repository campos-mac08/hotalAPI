package br.ifs.edu.cads.api.hotel.entity;

import br.ifs.edu.cads.api.hotel.enumeration.Posicao;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Categoria_Quarto")
public class CategoriaQuarto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String descricao;

    @Column(name = "maximo_hospedes")
    private int max_hospedes;

    @OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
    private List<Quarto> quartos;

    @Column(name = "valor_diaria")
    private BigDecimal valorDiaria;

    @Enumerated(EnumType.STRING)
    private Posicao posicao;

    @ManyToMany
    @JoinTable(name = "categoria_comodidade",
            joinColumns = @JoinColumn(name = "categoriaId"),
            inverseJoinColumns = @JoinColumn(name = "comodidadeId"))
    private List<Comodidades> comodidades;

    public CategoriaQuarto() {
    }

    public CategoriaQuarto(Long id, String nome, String descricao, int max_hospedes, BigDecimal valorDiaria, Posicao posicao) {
        this.id = id;
        this.nome = nome;
        this.descricao = descricao;
        this.max_hospedes = max_hospedes;
        this.valorDiaria = valorDiaria;
        this.posicao = posicao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getMax_hospedes() {
        return max_hospedes;
    }

    public void setMax_hospedes(int max_hospedes) {
        this.max_hospedes = max_hospedes;
    }

    public List<Quarto> getQuartos() {
        return quartos;
    }

    public void setQuartos(List<Quarto> quartos) {
        this.quartos = quartos;
    }

    public BigDecimal getValorDiaria() {
        return valorDiaria;
    }

    public void setValorDiaria(BigDecimal valorDiaria) {
        this.valorDiaria = valorDiaria;
    }

    public Posicao getPosicao() {
        return posicao;
    }

    public void setPosicao(Posicao posicao) {
        this.posicao = posicao;
    }

    public List<Comodidades> getComodidades() {
        return comodidades;
    }

    public void setComodidades(List<Comodidades> comodidades) {
        this.comodidades = comodidades;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        CategoriaQuarto that = (CategoriaQuarto) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
