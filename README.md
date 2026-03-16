# MCArepair

!\[Minecraft]\(https\://img.shields.io/badge/Minecraft-1.21.8-blue null)
!\[Paper]\(https\://img.shields.io/badge/Paper-API-green null)
!\[License]\(https\://img.shields.io/badge/License-MIT-orange null)

A Minecraft server plugin for detecting and monitoring MCA (Minecraft Region) files in real-time. This plugin helps identify missing or corrupted MCA files that may cause world loading issues.

## Features

- ✅ Real-time MCA file monitoring
- ✅ Automatic detection of missing MCA files
- ✅ Detection of potentially corrupted MCA files
- ✅ Detailed logging to independent log files
- ✅ Periodic automated scanning (configurable interval)
- ✅ Manual scan command support
- ✅ World load/unload event monitoring

## Requirements

- Minecraft 1.21.8
- Paper 1.21.8 or compatible server
- Java 21 or higher

## Installation

1. Download the latest release
2. Copy `MCArepair-1.0.0.jar` to your server's `plugins/` folder
3. Start or restart your server
4. The plugin will automatically create configuration and log files

## Configuration

The plugin creates a `config.yml` file in the `plugins/MCArepair/` folder on first run:

```yaml
# Detection interval (minutes)
detection-interval: 60

# Whether to automatically detect when world loads
auto-detect-on-world-load: true

# Logging settings
logging:
  # Enable logging
  enabled: true
  # Log level (INFO, WARNING, SEVERE)
  level: INFO
```

## Commands

| Command             | Permission      | Description                         |
| ------------------- | --------------- | ----------------------------------- |
| `/mcarepair check`  | `mcarepair.use` | Manually scan all MCA files         |
| `/mcarepair detect` | `mcarepair.use` | Manually scan all MCA files (alias) |
| `/mcarepair reload` | `mcarepair.use` | Reload plugin configuration         |
| `/mcarepair help`   | `mcarepair.use` | Show help message                   |

## Permissions

```yaml
permissions:
  mcarepair.use:
    description: "Allow using MCArepair commands"
    default: op
```

## Log Files

All MCA file detection results are logged to independent log files in `plugins/MCArepair/logs/`:

- Log file format: `mca-YYYY-MM-DD.log`
- Logs include: timestamp, file name, world name, and detection status
- Log levels:
  - **INFO**: General information
  - **WARNING**: Potentially corrupted files detected
  - **SEVERE**: Missing files or read errors

## How It Works

### MCA File Detection

The plugin performs the following checks on each `.mca` file:

1. **File existence**: Verifies the file actually exists on disk
2. **File size**: Ensures the file is at least 4096 bytes (minimum valid size)
3. **Header validation**: Checks the region file header for invalid offsets
4. **Readability**: Attempts to read the file to detect corruption

### Detection Schedule

- **Automatic**: Runs every 60 minutes (configurable in config.yml)
- **Manual**: Triggered by `/mcarepair check` command
- **On world load**: Monitors when worlds are loaded

## Troubleshooting

### Plugin not loading

- Check server logs for errors
- Ensure you're using Paper 1.21.8 or compatible
- Verify Java 21+ is installed

### No MCA files detected

- Check that the `region` folder exists in your world directories
- Verify the plugin has read permissions for world folders
- Check the log files for detailed error messages

### High server lag during scans

- Increase the detection interval in config.yml
- Consider disabling automatic scanning and use manual checks only
- Scan one world at a time using world-specific commands (future feature)

## Development

### Building from Source

```bash
mvn clean package -DskipTests
```

### Project Structure

```
src/main/java/cn/fzaao/mcarepair/
├── MCArepair.java           # Main plugin class
├── command/
│   └── MCACommand.java      # Command executor
├── listener/
│   └── WorldLoadListener.java  # World event listener
├── task/
│   └── MCADetectorTask.java    # MCA detection task
└── utils/
    └── Logger.java          # Logging utilities
```

### Dependencies

- [Paper API](https://papermc.io/) - Minecraft server API

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- Inspired by various Minecraft world repair tools
- Built with Paper API for optimal performance

## Support

For support, questions, or bug reports:

- Open an issue on GitHub
- Join our Discord server (if available)

***

**Author**: FZAoao\
**Version**: 1.0.0\
**Last Updated**: 2026-03-15
