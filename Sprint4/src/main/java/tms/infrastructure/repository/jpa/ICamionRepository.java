package tms.infrastructure.repository.jpa;

import java.util.List;
import java.util.Optional;
import tms.domain.model.entity.Camion;
import tms.domain.model.enums.StatusCamion;
import tms.domain.model.vo.NrInmatriculare;

/** Repository „complet” pentru camioane: CRUD + căutări după număr și status. */
public interface ICamionRepository extends IRepository<Camion, Long> {

    Optional<Camion> findByNrInmatriculare(NrInmatriculare nrInmatriculare);

    List<Camion> findByStatusTehnic(StatusCamion status);
}
