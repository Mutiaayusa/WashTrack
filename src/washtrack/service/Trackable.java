package washtrack.service;

import washtrack.model.StatusCucian;

public interface Trackable {
    StatusCucian getStatusTerkini();

    int getProgres();

    int getEstimasiDetik();
}