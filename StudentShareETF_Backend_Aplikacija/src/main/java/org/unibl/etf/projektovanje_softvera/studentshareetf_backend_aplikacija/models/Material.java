package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "MATERIJAL")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaterijalId")
    private Integer materialId;

    @ManyToOne
    @JoinColumn(name = "PredmetId", nullable = false)
    private Subject subject;

    @ManyToOne
    @JoinColumn(name = "StudentId",  nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "ModeratorId")
    private User moderator;

    @Column(name = "file_key", nullable = false)
    private String fileKey;

    @Column(name = "Naziv", nullable = false)
    private String name;

    @Column(name = "Opis")
    private String description;

    @Column(name = "DatumPostavljanja")
    private LocalDateTime date;

    @Column(name = "Kategorija", nullable = false)
    private String category;

    @Column(name = "Odobren", nullable = false)
    private boolean approved;

    @Column(name = "Odbijen", nullable = false)
    private boolean rejected;

    @Column(name = "DatumObrade")
    private LocalDateTime processedDate;

    @Version
    @Column(name = "Version")
    private Long version = 0L;

    @OneToMany(
            mappedBy = "materijal",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<MaterialComments> comments = new ArrayList<>();

    @OneToMany(
            mappedBy = "materijal",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<MaterialReview> reviews = new ArrayList<>();

    @OneToMany(
            mappedBy = "material",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<SavedMaterial> savedMaterials = new ArrayList<>();

    public Material() {}

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public User getModerator() {
        return moderator;
    }

    public void setModerator(User moderator) {
        this.moderator = moderator;
    }

    public Integer getMaterialId() {
        return materialId;
    }
    public void setMaterialId(Integer materialId) {
        this.materialId = materialId;
    }

    public String getFileKey() {
        return fileKey;
    }
    public void setFileKey(String fileKey) {
        this.fileKey = fileKey;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getDate() {
        return date;
    }
    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public String getCategory() {
        return category;
    }
    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isApproved() {
        return approved;
    }
    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public boolean isRejected() {
        return rejected;
    }
    public void setRejected(boolean rejected) {
        this.rejected = rejected;
    }

    public LocalDateTime getProcessedDate() {
        return processedDate;
    }
    public void setProcessedDate(LocalDateTime processedDate) {
        this.processedDate = processedDate;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public void setDatumVrijeme(LocalDateTime datumVrijeme) {
        this.date = datumVrijeme;
    }
    public LocalDateTime getDatumVrijeme() {
        return date;
    }

    public List<MaterialComments> getComments() {
        return comments;
    }

    public void setComments(List<MaterialComments> comments) {
        this.comments = comments;
    }
}
