package br.com.alura.screenmatch.model;

import br.com.alura.screenmatch.service.ConsultaGemini;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

//defini como  tabela no banco
@Entity
@Table (name = "series")
public class Serie{
    @Id
    @GeneratedValue (strategy = GenerationType.IDENTITY) // faz que o id seja auto incremental
    private long id;
    @Column (unique = true) //o atribuito "titulo" nunca se repete
    private String titulo;
    private Integer totalTemporadas;
    private Double avaliacao;
    private String dataLancamento;
    @Enumerated (EnumType.STRING)
    private Categoria genero;
    private String atores;
    private String sinopse;
    private String poster;

    @OneToMany(mappedBy = "serie") //relaciona a tabela Serie com Episodio
    private List<Episodio> episodios = new ArrayList<>();

    public Serie() {}

    public Serie(DadosSerie dadosSerie){
        this.titulo = dadosSerie.titulo();
        this.totalTemporadas = dadosSerie.totalTemporadas();
        this.avaliacao = OptionalDouble.of(Double.valueOf(dadosSerie.avaliacao())).orElse(0);
        this.dataLancamento = dadosSerie.dataLancamento();
        this.genero = Categoria.fromString(dadosSerie.genero().split(",")[0].trim()); //pega a primeira palavra antes da virgula
        this.atores = dadosSerie.atores();
        this.sinopse = ConsultaGemini.obterTraducao(dadosSerie.sinopse()).trim();
        this.poster = dadosSerie.poster();
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public Integer getTotalTemporadas() {
        return totalTemporadas;
    }

    public void setTotalTemporadas(Integer totalTemporadas) {
        this.totalTemporadas = totalTemporadas;
    }

    public Double getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(Double avaliacao) {
        this.avaliacao = avaliacao;
    }

    public String getDataLancamento() {
        return dataLancamento;
    }

    public void setDataLancamento(String dataLancamento) {
        this.dataLancamento = dataLancamento;
    }

    public Categoria getGenero() {
        return genero;
    }

    public void setGenero(Categoria genero) {
        this.genero = genero;
    }

    public String getAtores() {
        return atores;
    }

    public void setAtores(String atores) {
        this.atores = atores;
    }

    public String getSinopse() {
        return sinopse;
    }

    public void setSinopse(String sinopse) {
        this.sinopse = sinopse;
    }

    public String getPoster() {
        return poster;
    }

    public void setPoster(String poster) {
        this.poster = poster;
    }

    public List<Episodio> getEpisodios() {
        return episodios;
    }

    public void setEpisodios(List<Episodio> episodios) {
        this.episodios = episodios;
    }

    @Override
    public String toString() {
        return  "Gênero= '" + genero + '\'' +
                ", título= '" + titulo + '\'' +
                ", Total de temporadas= '" + totalTemporadas + '\'' +
                ", Avaliação= '" + avaliacao + '\'' +
                ", Data de lancamento= '" + dataLancamento + '\'' +
                ", Atores= '" + atores + '\'' +
                ", Poster= '" + poster + '\'' +
                ", Sinopse= '" + sinopse + '\'';
    }
}
