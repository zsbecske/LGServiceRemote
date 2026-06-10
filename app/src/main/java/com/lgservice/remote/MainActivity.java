package com.lgservice.remote;

import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private ConsumerIrManager irManager;
    private TextView statusText;

    // LG IR codes use NEC protocol at 38000 Hz carrier frequency.
    // Each pulse/space unit = 1/38000 s ≈ 26.3 µs
    // NEC leader: 9ms pulse (342 units) + 4.5ms space (171 units)
    // Bit '1': 560µs pulse + 1690µs space  ≈ 21 + 64 units
    // Bit '0': 560µs pulse + 560µs space   ≈ 21 + 21 units
    // Trailing: 560µs pulse
    //
    // LG NEC address byte: 0x20 (LSB first)
    // IN-START  command: 0xEF  (decimal 239)
    // EZ-ADJUST command: 0xEE  (decimal 238)
    // IN-STOP   command: 0x5B  (decimal 91)
    //
    // Full NEC frame = leader + address(8) + ~address(8) + command(8) + ~command(8) + stop

    private static final int CARRIER_FREQ = 38000; // Hz

    // Pulse widths in microseconds
    private static final int LEADER_PULSE  = 9000;
    private static final int LEADER_SPACE  = 4500;
    private static final int BIT_PULSE     = 560;
    private static final int ONE_SPACE     = 1690;
    private static final int ZERO_SPACE    = 560;
    private static final int STOP_PULSE    = 560;

    // LG address = 0x20
    private static final int LG_ADDRESS = 0x20;

    // LG service menu command codes
    private static final int CMD_IN_START  = 0xEF;
    private static final int CMD_EZ_ADJUST = 0xEE;
    private static final int CMD_IN_STOP   = 0x5B;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        statusText = findViewById(R.id.statusText);
        irManager = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);

        if (irManager == null || !irManager.hasIrEmitter()) {
            statusText.setText("⚠ No IR emitter found on this device.");
            disableButtons();
            return;
        }

        statusText.setText("IR emitter ready.");

        Button btnInStart = findViewById(R.id.btnInStart);
        Button btnEzAdjust = findViewById(R.id.btnEzAdjust);
        Button btnInStop = findViewById(R.id.btnInStop);

        btnInStart.setOnClickListener(v -> sendCommand("IN-START", CMD_IN_START));
        btnEzAdjust.setOnClickListener(v -> sendCommand("EZ-ADJUST", CMD_EZ_ADJUST));
        btnInStop.setOnClickListener(v -> sendCommand("IN-STOP", CMD_IN_STOP));
    }

    private void sendCommand(String name, int commandByte) {
        if (irManager == null || !irManager.hasIrEmitter()) {
            Toast.makeText(this, "IR emitter not available", Toast.LENGTH_SHORT).show();
            return;
        }

        int[] pattern = buildNecPattern(LG_ADDRESS, commandByte);
        irManager.transmit(CARRIER_FREQ, pattern);

        statusText.setText("Sent: " + name);
        Toast.makeText(this, "✓ " + name + " sent", Toast.LENGTH_SHORT).show();
    }

    /**
     * Builds a full NEC IR burst pattern.
     *
     * @param address  8-bit device address (e.g. 0x20 for LG)
     * @param command  8-bit command code
     * @return int[] of alternating pulse/space durations in microseconds
     */
    private int[] buildNecPattern(int address, int command) {
        // NEC frame = leader(2) + 8 addr bits(16) + 8 ~addr bits(16) + 8 cmd bits(16) + 8 ~cmd bits(16) + stop(1)
        // Total = 2 + 64 + 1 = 67 entries
        int[] pattern = new int[67];
        int idx = 0;

        // Leader
        pattern[idx++] = LEADER_PULSE;
        pattern[idx++] = LEADER_SPACE;

        // Address byte (LSB first)
        idx = appendByte(pattern, idx, address);

        // Inverted address byte
        idx = appendByte(pattern, idx, (~address) & 0xFF);

        // Command byte (LSB first)
        idx = appendByte(pattern, idx, command);

        // Inverted command byte
        idx = appendByte(pattern, idx, (~command) & 0xFF);

        // Stop bit (trailing pulse)
        pattern[idx] = STOP_PULSE;

        return pattern;
    }

    private int appendByte(int[] pattern, int idx, int byteVal) {
        for (int bit = 0; bit < 8; bit++) {
            pattern[idx++] = BIT_PULSE;
            if ((byteVal & (1 << bit)) != 0) {
                pattern[idx++] = ONE_SPACE;
            } else {
                pattern[idx++] = ZERO_SPACE;
            }
        }
        return idx;
    }

    private void disableButtons() {
        int[] ids = {R.id.btnInStart, R.id.btnEzAdjust, R.id.btnInStop};
        for (int id : ids) {
            Button b = findViewById(id);
            if (b != null) b.setEnabled(false);
        }
    }
}
