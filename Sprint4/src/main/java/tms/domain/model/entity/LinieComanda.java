package tms.domain.model.entity;

import com.fasterxml.jackson.annotation.*;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import tms.infrastructure.persistence.listener.LinieComandaCalculListener;

/** Componentă a agregatului ComandaTransport: o linie de marfă. Greutatea și volumul total sunt câmpuri calculate (RB-44). */
@Entity
@JsonRootName("linieComanda")
@Table(name = "linie_comanda")
@EntityListeners(LinieComandaCalculListener.class)
public class LinieComanda extends AbstractEntity {

    @NotBlank(message = "RB-12: Descrierea mărfii este obligatorie")
    @Column(name = "descriere_marfa", length = 300)
    private String descriereMarfa;

    @NotNull(message = "RB-12: Cantitatea este obligatorie")
    @Positive(message = "RB-12: Cantitatea trebuie să fie pozitivă")
    @Column(name = "cantitate", nullable = false)
    private Integer cantitate;

    @NotNull(message = "RB-12: Greutatea unitară este obligatorie")
    @Positive(message = "RB-12: Greutatea unitară trebuie să fie pozitivă")
    @Column(name = "greutate_unitara_kg", precision = 12, scale = 3)
    private BigDecimal greutateUnitaraKg;

    @NotNull(message = "RB-12: Volumul unitar este obligatoriu")
    @Positive(message = "RB-12: Volumul unitar trebuie să fie pozitiv")
    @Column(name = "volum_unitar_m3", precision = 12, scale = 3)
    private BigDecimal volumUnitarM3;

    @Column(name = "greutate_totala_kg", precision = 14, scale = 3)
    private BigDecimal greutateTotalaKg = BigDecimal.ZERO;

    @Column(name = "volum_total_m3", precision = 14, scale = 3)
    private BigDecimal volumTotalM3 = BigDecimal.ZERO;

    @JsonBackReference("linii")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "comanda_id", nullable = false)
    private ComandaTransport comanda;

    public String getDescriereMarfa() { return descriereMarfa; }
    public void setDescriereMarfa(String descriereMarfa) { this.descriereMarfa = descriereMarfa; }

    public Integer getCantitate() { return cantitate; }
    public void setCantitate(Integer cantitate) { this.cantitate = cantitate; }

    public BigDecimal getGreutateUnitaraKg() { return greutateUnitaraKg; }
    public void setGreutateUnitaraKg(BigDecimal greutateUnitaraKg) { this.greutateUnitaraKg = greutateUnitaraKg; }

    public BigDecimal getVolumUnitarM3() { return volumUnitarM3; }
    public void setVolumUnitarM3(BigDecimal volumUnitarM3) { this.volumUnitarM3 = volumUnitarM3; }

    public BigDecimal getGreutateTotalaKg() { return greutateTotalaKg; }
    public void setGreutateTotalaKg(BigDecimal greutateTotalaKg) { this.greutateTotalaKg = greutateTotalaKg; }

    public BigDecimal getVolumTotalM3() { return volumTotalM3; }
    public void setVolumTotalM3(BigDecimal volumTotalM3) { this.volumTotalM3 = volumTotalM3; }

    public ComandaTransport getComanda() { return comanda; }
    public void setComanda(ComandaTransport comanda) { this.comanda = comanda; }

}
