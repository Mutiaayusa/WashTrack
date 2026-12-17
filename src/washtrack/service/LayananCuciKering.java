package washtrack.service;

import washtrack.model.StatusCucian;

public class LayananCuciKering extends LayananLaundry {

    public LayananCuciKering() {
        super("Cuci Kering", 5000);
    }

    @Override
    public StatusCucian[] getTahapan() {
        return new StatusCucian[] {
            StatusCucian.DICUCI,
            StatusCucian.DIKERINGKAN
        };
    }

    @Override
    public int getDurasiPerTahap() {

        return 3500;
    }
}