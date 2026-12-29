包

导入android.content.Intent
导入 android.net.Uri
导入 android.os.Build
导入 android.os.Bundle
导入 android.provider.Settings
导入 androidx.appcompat.app.AppCompatActivity

班级 MainActivity : AppCompatActivity()

覆盖 有趣 onCreate(savedInstanceState: Bundle?) {
        超级.onCreate(savedInstanceState)
如果 (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(这个)) {
值 intent = Intent(
Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
Uri.parse(包:$packageName)
            )
startActivity(intent)
} 其他情况 {
开始浮动()
        }
    }

覆盖 有趣 onResume() {
超级.onResume()
如果 (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(这个)) {
开始浮动()
        }
    }

    私有的 有趣的 startFloating() {
启动前台服务(意图(
        finish()
    }
  }
