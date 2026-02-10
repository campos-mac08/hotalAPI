package br.ifs.edu.cads.api.hotel.entity;

import br.ifs.edu.cads.api.hotel.entity.acessories.ReservaQuarto;
import br.ifs.edu.cads.api.hotel.enumeration.StatusQuarto;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "Quartos")
public class Quarto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bloco")
    private int numBloco;

    @Column(name = "andar")
    private int numAndar;

    @ManyToOne
    @JoinColumn(name = "categoria_id")
    private CategoriaQuarto categoria;

    @OneToMany(mappedBy = "quarto", cascade = CascadeType.ALL)
    private List<ReservaQuarto> reservaQuarto;

    @Enumerated(EnumType.STRING)
    private StatusQuarto status;

    public Quarto() {
    }

    public Quarto(int numBloco, Long id, CategoriaQuarto categoria, int numAndar) {
        this.numBloco = numBloco;
        this.id = id;
        this.categoria = categoria;
        this.numAndar = numAndar;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNumBloco() {
        return numBloco;
    }

    public void setNumBloco(int numBloco) {
        this.numBloco = numBloco;
    }

    public int getNumAndar() {
        return numAndar;
    }

    public void setNumAndar(int numAndar) {
        this.numAndar = numAndar;
    }

    public CategoriaQuarto getCategoria() {
        return categoria;
    }

    public void setCategoria(CategoriaQuarto categoria) {
        this.categoria = categoria;
    }

    public StatusQuarto getStatus() {
        return status;
    }

    public void setStatus(StatusQuarto status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;

        Quarto quarto = (Quarto) o;
        return id.equals(quarto.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Quarto{" +
                "id=" + id +
                ", numBloco=" + numBloco +
                ", numAndar=" + numAndar +
                ", categoria=" + categoria +
                ", status=" + status +
                '}';
    }
}
