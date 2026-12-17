package washtrack.service;

import washtrack.model.StatusCucian;

public class LayananExpress extends LayananLaundry {

    public LayananExpress() {
        super("Express", 12000);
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

        return 2000;
    }
}
