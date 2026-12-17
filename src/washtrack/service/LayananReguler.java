package washtrack.service;

import washtrack.model.StatusCucian;

public class LayananReguler extends LayananLaundry {

    public LayananReguler() {
        super("Reguler", 7000);
    }

    @Override
    public StatusCucian[] getTahapan() {
        return new StatusCucian[] {
            StatusCucian.DICUCI,
            StatusCucian.DIKERINGKAN,
            StatusCucian.DISETRIKA
        };
    }

    @Override
    public int getDurasiPerTahap() {

        return 4000;
    }
}
