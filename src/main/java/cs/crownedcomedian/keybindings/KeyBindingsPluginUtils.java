package cs.crownedcomedian.keybindings;

import io.github.jna4usb.purejavahidapi.HidDevice;
import io.github.jna4usb.purejavahidapi.HidDeviceInfo;
import io.github.jna4usb.purejavahidapi.PureJavaHidApi;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

public class KeyBindingsPluginUtils {

//    public interface Observer {
//        void report(String msg);
//    }

//    public static List<HidDevice> keyboards;

//    static void linkKeyboards(Observer observer) throws IOException {
//        observer.report(ChatColor.DARK_PURPLE + "Linking keyboards..." + ChatColor.RESET);
//        keyboards = new ArrayList<>();
//        List<HidDeviceInfo> devices = PureJavaHidApi.enumerateDevices();
//
//        for (HidDeviceInfo info : devices) {
//            if (info.getVendorId() == (short)0xCB10 && info.getProductId() == (short)0x2133) {
//                HidDevice keyboardDevice = PureJavaHidApi.openDevice(info);
//
//                try {
//                    linkKeyboard(keyboardDevice);
//                } catch (IllegalArgumentException e) {
//                    KeyBindings.log.severe(e.getMessage());
//                }
//            }
//        }
//    }

//    static void unlinkKeyboards() throws IOException {
//        Bukkit.getServer().getLogger().log(Level.INFO, ChatColor.DARK_PURPLE  + "Unlinking keyboards..." + ChatColor.DARK_PURPLE);
//
//        for(HidDevice keyboard : keyboards) {
//            keyboard.setInputReportListener(null);
//        }
//
//        keyboards = new ArrayList<>();
//    }

//    static void linkKeyboard(HidDevice keyboardDevice) throws IllegalArgumentException {
//        sendMsgToKeyboard(keyboardDevice, "Link............................".getBytes());
//
//        keyboardDevice.setInputReportListener((source, Id, data, len) -> KeyBindings.inputReceived(new String(data)));
//
//        keyboards.add(keyboardDevice);
//    }

    static void sendMsgToAllKeyboards(String msg) throws IOException {
//        for(HidDevice keyboard : keyboards) {
//            sendMsgToKeyboard(keyboard, msg.getBytes());
//        }
    }

//    private static void sendMsgToKeyboard(HidDevice keyboardDevice, byte[] msg) throws IllegalArgumentException{
//        keyboardDevice.setOutputReport((byte) 0, msg, 32);
//    }
}
