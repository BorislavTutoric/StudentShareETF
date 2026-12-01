package org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.services;

import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.enums.Modul;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.enums.TipAkcije;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.MaterialCommentResponse;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.dto.MaterialCommentResponseForModerator;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.exceptions.EntityNotFoundException;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.exceptions.UserNotFoundException;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.Material;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.MaterialComments;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.repositories.MaterialCommentRepository;
import org.unibl.etf.projektovanje_softvera.studentshareetf_backend_aplikacija.models.User;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MaterialCommentService {

    private final MaterialCommentRepository materialCommentRepository;
    private final UserService userService;
    private final StudentService studentService;
    private final MaterialService materialService;
    private final AuditLogService auditLogService;
    private final NotificationsService  notificationsService;

    public List<MaterialCommentResponse> getCommentsByMaterialId(Integer materialId, String username) {

        List<MaterialComments> comments = materialCommentRepository.findCommentsOfActiveUsersByMaterial(materialId);
        List<MaterialCommentResponse> commentResponses = new ArrayList<>();
        for (MaterialComments comment : comments) {
            User user = comment.getKorisnik();
            if (username.equals(user.getUsername())) {
                commentResponses.add(new MaterialCommentResponse(comment.getId(), comment.getSadrzaj(), comment.getDatumVrijeme(), user.getName(), user.getSurname(), true));
            } else {
                commentResponses.add(new MaterialCommentResponse(comment.getId(), comment.getSadrzaj(), comment.getDatumVrijeme(), user.getName(), user.getSurname(), false));
            }
        }
        return commentResponses;
    }

    @Transactional
    public MaterialCommentResponse postComment(String username, String content, Integer materialId) throws UserNotFoundException, EntityNotFoundException {
        User user = userService.getUserByUsername(username);
        Material material = materialService.getMaterialById(materialId);
        LocalDateTime  dateTime = LocalDateTime.now();
        MaterialComments materialComment = new MaterialComments(content, dateTime, material, user);
        materialCommentRepository.saveAndFlush(materialComment);
        auditLogService.log(user, TipAkcije.KOMENTARISANJE, Modul.MATERIJALI, "KOMENTAR_MATERIJALA", materialComment.getId(),
                "Korisnik \"" + user.getUsername() + "\" je komentarisao materijal \"" + material.getName()
                        + "\": " + AuditLogService.isjecak(content));
        return new MaterialCommentResponse(materialComment.getId(), materialComment.getSadrzaj(), dateTime, user.getName(), user.getSurname(), true);
    }

    public void commentReport(Integer commentId) throws EntityNotFoundException {
        Optional<MaterialComments> materialComment = materialCommentRepository.findById(commentId);
        if (materialComment.isPresent()){
            MaterialComments matComment = materialComment.get();
            if(!matComment.getPrijavljen()){
                matComment.setPrijavljen(true);
                materialCommentRepository.save(matComment);
            }
            User prijavio = auditLogService.trenutniKorisnik();
            auditLogService.log(prijavio, TipAkcije.PRIJAVA_SADRZAJA, Modul.MATERIJALI, "KOMENTAR_MATERIJALA", matComment.getId(),
                    "Korisnik \"" + (prijavio != null ? prijavio.getUsername() : "nepoznat")
                            + "\" je prijavio komentar na materijal moderatoru: " + AuditLogService.isjecak(matComment.getSadrzaj()));
        }else{
            throw new EntityNotFoundException("Komentar nije pronadjen!");
        }
    }

    @Transactional
    public void commentDelete(Integer commentId) throws EntityNotFoundException {
        MaterialComments komentar = materialCommentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Komentar nije pronađen!"));

        User izvrsilac = auditLogService.trenutniKorisnik();
        boolean autor = izvrsilac != null && komentar.getKorisnik().getUserId().equals(izvrsilac.getUserId());
        boolean moderator = izvrsilac != null && "MODERATOR_ZA_MATERIJALE".equals(izvrsilac.getRole());
        if (!autor && !moderator) {
            throw new AccessDeniedException("Nemate pravo obrisati ovaj komentar!");
        }

        materialCommentRepository.deleteById(commentId);

        auditLogService.log(izvrsilac, TipAkcije.BRISANJE_KOMENTARA, Modul.MATERIJALI, "KOMENTAR_MATERIJALA", commentId,
                "Korisnik \"" + (izvrsilac != null ? izvrsilac.getUsername() : "nepoznat") + "\" je obrisao komentar na materijal \""
                        + komentar.getMaterijal().getName() + "\": " + AuditLogService.isjecak(komentar.getSadrzaj()));
    }

    @Transactional(readOnly = true)
    public List<MaterialCommentResponseForModerator> getPendingMaterialCommentForModerator() {

        List<MaterialComments> pendingMaterials = materialCommentRepository.findByPrijavljenTrue();

        return pendingMaterials.stream().map(comment -> {
            MaterialCommentResponseForModerator response = new MaterialCommentResponseForModerator();
            response.setCommentId(comment.getId());
            response.setContent(comment.getSadrzaj());
            response.setDate(comment.getDatumVrijeme().toString());
            response.setMyComment(false);
            response.setStudentId(comment.getKorisnik().getUserId());
            String name = comment.getKorisnik().getName() + " " + comment.getKorisnik().getSurname() + " (" + comment.getKorisnik().getUsername() + ")";
            response.setStudentName(name);
            return response;
        }).collect(Collectors.toList());
    }

    @Transactional
    public void reviewMaterialComment(Integer commentId, boolean approved, String username) throws EntityNotFoundException {

        User moderator = userService.getUserByUsername(username);

        MaterialComments materialComments = materialCommentRepository.findById(commentId)
                .orElseThrow(() -> new EntityNotFoundException("Komentar ne postoji"));

        if(approved) {
            materialComments.setPrijavljen(false);
            materialCommentRepository.save(materialComments);

            String description = "Moderator: " + moderator.getUsername() + " je odbio zahtjev za uklanjanje komentara korisnika :" + materialComments.getKorisnik().getUsername() + " sadržaja \"" + materialComments.getSadrzaj() + "\".";
            auditLogService.log(moderator, TipAkcije.ODBIJANJE, Modul.MODERACIJA, "KOMENTAR_MATERIJALA", materialComments.getId(), description);

        }
        else
        {
            materialCommentRepository.delete(materialComments);

            String description = "Moderator: " + moderator.getUsername() + " je obrisao komentar korisnika: " + materialComments.getKorisnik().getUsername() + " čiji je sadržaj \"" + materialComments.getSadrzaj() + "\".";
            auditLogService.log(moderator, TipAkcije.BRISANJE_SADRZAJA, Modul.MODERACIJA, "KOMENTAR_MATERIJALA", materialComments.getId(), description);

            String title = "Obavještenje o uklanjanju komentara";
            String message = "Vaš komentar \"" +  materialComments.getSadrzaj() + "\" je uklonjen.";
            notificationsService.createNotification(title, message,studentService.getStudentByUser(materialComments.getKorisnik()),LocalDateTime.now(),LocalDateTime.now());
        }
    }
}
