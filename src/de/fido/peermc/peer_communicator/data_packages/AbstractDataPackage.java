package de.fido.peermc.peer_communicator.data_packages;

public abstract class AbstractDataPackage {
    private final int MAX_RETRIES = 10;
    private int retries = 0;
    private Boolean submitted = false;

    protected abstract void localSubmit();

    public void submit() {
        if (this.submitted) {
            throw new RuntimeException("This package was already submitted!");
        }

        if(retries >= MAX_RETRIES) {
            throw new RuntimeException("To many retries for this package!");
        }

        try {
            this.localSubmit();
            this.submitted = true;
        } catch (Exception e){
            try {
                Thread.sleep(100);
            } catch (InterruptedException ex) {
                throw new RuntimeException(ex);
            }
            retries++;
            this.submit(); // Retry
        }
    }
}
