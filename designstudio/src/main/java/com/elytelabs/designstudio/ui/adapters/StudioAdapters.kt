package com.elytelabs.designstudio.ui.adapters

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.elytelabs.designstudio.R
import com.elytelabs.designstudio.databinding.ItemStudioBackdropBinding
import com.elytelabs.designstudio.databinding.ItemStudioColorBinding
import com.elytelabs.designstudio.databinding.ItemStudioFilterBinding
import com.elytelabs.designstudio.databinding.ItemStudioFontBinding
import com.elytelabs.designstudio.databinding.ItemStudioFrameBinding
import com.elytelabs.designstudio.core.*
import androidx.core.graphics.toColorInt

private fun resolveAttrColor(context: Context, attr: Int): Int {
    val typedValue = TypedValue()
    context.theme.resolveAttribute(attr, typedValue, true)
    return typedValue.data
}

class StudioBackdropAdapter(
    private val items: List<BackgroundStyle>,
    private val onSelect: (BackgroundStyle) -> Unit
) : RecyclerView.Adapter<StudioBackdropAdapter.ViewHolder>() {

    var selectedIndex = 0

    inner class ViewHolder(val binding: ItemStudioBackdropBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStudioBackdropBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val context = holder.itemView.context
        val isSelected = position == selectedIndex

        val primaryColor = resolveAttrColor(context, android.R.attr.colorPrimary)
        val outlineColor = resolveAttrColor(context, com.google.android.material.R.attr.colorOutlineVariant)

        holder.binding.cardBackdrop.strokeColor = if (isSelected) primaryColor else outlineColor
        holder.binding.cardBackdrop.strokeWidth = if (isSelected) 3.dpToPx(context) else 1.dpToPx(context)

        when (item) {
            is BackgroundStyle.ImageBg -> {
                holder.binding.ivBackdrop.setImageResource(item.resId)
            }
            is BackgroundStyle.GradientBg -> {
                val gd = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, item.colors).apply {
                    cornerRadius = 10f.dpToPx(context).toFloat()
                }
                holder.binding.ivBackdrop.setImageDrawable(gd)
            }
            is BackgroundStyle.SolidColorBg -> {
                holder.binding.ivBackdrop.setImageDrawable(null)
                holder.binding.ivBackdrop.setBackgroundColor(item.color)
            }
            is BackgroundStyle.GalleryImage -> {
                holder.binding.ivBackdrop.setImageURI(item.uri)
            }
        }

        holder.itemView.setOnClickListener {
            val prev = selectedIndex
            selectedIndex = holder.bindingAdapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedIndex)
            onSelect(item)
        }
    }

    override fun getItemCount(): Int = items.size
}

class StudioFontAdapter(
    private val fonts: List<StudioFont>,
    private val onSelect: (StudioFont) -> Unit
) : RecyclerView.Adapter<StudioFontAdapter.ViewHolder>() {

    var selectedIndex = 0

    inner class ViewHolder(val binding: ItemStudioFontBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStudioFontBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = fonts[position]
        val context = holder.itemView.context
        val isSelected = position == selectedIndex

        val primaryColor = resolveAttrColor(context, android.R.attr.colorPrimary)
        val primaryContainer = resolveAttrColor(context, com.google.android.material.R.attr.colorPrimaryContainer)
        val surfaceColor = resolveAttrColor(context, com.google.android.material.R.attr.colorSurface)
        val outlineColor = resolveAttrColor(context, com.google.android.material.R.attr.colorOutlineVariant)
        val onPrimaryContainer = resolveAttrColor(context, com.google.android.material.R.attr.colorOnPrimaryContainer)
        val onSurface = resolveAttrColor(context, com.google.android.material.R.attr.colorOnSurface)
        val onSurfaceVariant = resolveAttrColor(context, com.google.android.material.R.attr.colorOnSurfaceVariant)

        holder.binding.cardFont.setCardBackgroundColor(if (isSelected) primaryContainer else surfaceColor)
        holder.binding.cardFont.strokeColor = if (isSelected) primaryColor else outlineColor
        holder.binding.cardFont.strokeWidth = if (isSelected) 2.5f.dpToPx(context).toInt() else 1.dpToPx(context)

        holder.binding.tvFontSample.text = item.sampleText
        holder.binding.tvFontName.text = item.name

        holder.binding.tvFontSample.setTextColor(if (isSelected) onPrimaryContainer else onSurface)
        holder.binding.tvFontName.setTextColor(if (isSelected) onPrimaryContainer else onSurfaceVariant)

        val tf: Typeface? = if (item.fontResId != 0) {
            try {
                ResourcesCompat.getFont(context, item.fontResId)
            } catch (_: Exception) {
                Typeface.DEFAULT
            }
        } else {
            when (item.id) {
                "default_serif" -> Typeface.SERIF
                "default_mono" -> Typeface.MONOSPACE
                "default_casual" -> Typeface.create("casual", Typeface.NORMAL)
                "default_cursive" -> Typeface.create("cursive", Typeface.NORMAL)
                else -> Typeface.SANS_SERIF
            }
        }
        holder.binding.tvFontSample.typeface = tf

        holder.itemView.setOnClickListener {
            val prev = selectedIndex
            selectedIndex = holder.bindingAdapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedIndex)
            onSelect(item)
        }
    }

    override fun getItemCount(): Int = fonts.size
}

class StudioFilterAdapter(
    private val filters: List<FilterEffect>,
    private val onSelect: (FilterEffect) -> Unit
) : RecyclerView.Adapter<StudioFilterAdapter.ViewHolder>() {

    var selectedIndex = 0

    inner class ViewHolder(val binding: ItemStudioFilterBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStudioFilterBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = filters[position]
        val context = holder.itemView.context
        val isSelected = position == selectedIndex

        val primaryColor = resolveAttrColor(context, android.R.attr.colorPrimary)
        val outlineColor = resolveAttrColor(context, com.google.android.material.R.attr.colorOutlineVariant)
        val onSurfaceColor = resolveAttrColor(context, com.google.android.material.R.attr.colorOnSurface)
        val onSurfaceVariantColor = resolveAttrColor(context, com.google.android.material.R.attr.colorOnSurfaceVariant)

        holder.binding.cardFilterPreview.strokeColor = if (isSelected) primaryColor else outlineColor
        holder.binding.cardFilterPreview.strokeWidth = if (isSelected) 3.dpToPx(context) else 1.dpToPx(context)

        holder.binding.tvFilterTitle.text = item.title
        holder.binding.tvFilterTitle.setTextColor(if (isSelected) onSurfaceColor else onSurfaceVariantColor)
        holder.binding.tvFilterTitle.setTypeface(null, if (isSelected) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)

        val gd = GradientDrawable(GradientDrawable.Orientation.TL_BR, item.previewGradientColors).apply {
            cornerRadius = 14f.dpToPx(context)
        }
        holder.binding.viewFilterGradient.background = gd

        holder.binding.ivFilterCheck.visibility = if (isSelected) View.VISIBLE else View.GONE

        holder.itemView.setOnClickListener {
            val prev = selectedIndex
            selectedIndex = holder.bindingAdapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedIndex)
            onSelect(item)
        }
    }

    override fun getItemCount(): Int = filters.size
}

class StudioFrameAdapter(
    private val frames: List<FrameStyle>,
    private val onSelect: (FrameStyle) -> Unit
) : RecyclerView.Adapter<StudioFrameAdapter.ViewHolder>() {

    var selectedIndex = 0

    inner class ViewHolder(val binding: ItemStudioFrameBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStudioFrameBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = frames[position]
        val context = holder.itemView.context
        val isSelected = position == selectedIndex

        val primaryColor = resolveAttrColor(context, android.R.attr.colorPrimary)
        val primaryContainer = resolveAttrColor(context, com.google.android.material.R.attr.colorPrimaryContainer)
        val surfaceColor = resolveAttrColor(context, com.google.android.material.R.attr.colorSurface)
        val outlineColor = resolveAttrColor(context, com.google.android.material.R.attr.colorOutlineVariant)
        val onPrimaryContainer = resolveAttrColor(context, com.google.android.material.R.attr.colorOnPrimaryContainer)
        val onSurface = resolveAttrColor(context, com.google.android.material.R.attr.colorOnSurface)

        holder.binding.cardFrameItem.setCardBackgroundColor(if (isSelected) primaryContainer else surfaceColor)
        holder.binding.cardFrameItem.strokeColor = if (isSelected) primaryColor else outlineColor
        holder.binding.cardFrameItem.strokeWidth = if (isSelected) 2.5f.dpToPx(context).toInt() else 1.dpToPx(context)

        holder.binding.tvFrameTitle.text = item.title
        holder.binding.tvFrameTitle.setTextColor(if (isSelected) onPrimaryContainer else onSurface)
        holder.binding.ivFrameIcon.setColorFilter(if (isSelected) onPrimaryContainer else onSurface)

        holder.itemView.setOnClickListener {
            val prev = selectedIndex
            selectedIndex = holder.bindingAdapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedIndex)
            onSelect(item)
        }
    }

    override fun getItemCount(): Int = frames.size
}

class StudioColorAdapter(
    private val colors: List<StudioColorItem>,
    private val onSelect: (StudioColorItem) -> Unit
) : RecyclerView.Adapter<StudioColorAdapter.ViewHolder>() {

    var selectedIndex = 0

    inner class ViewHolder(val binding: ItemStudioColorBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemStudioColorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = colors[position]
        val context = holder.itemView.context
        val isSelected = position == selectedIndex

        val primaryColor = resolveAttrColor(context, android.R.attr.colorPrimary)
        val outlineColor = resolveAttrColor(context, com.google.android.material.R.attr.colorOutlineVariant)
        val onSurfaceColor = resolveAttrColor(context, com.google.android.material.R.attr.colorOnSurface)
        val onSurfaceVariantColor = resolveAttrColor(context, com.google.android.material.R.attr.colorOnSurfaceVariant)

        holder.binding.tvColorName.text = item.name
        holder.binding.tvColorName.setTextColor(if (isSelected) onSurfaceColor else onSurfaceVariantColor)
        holder.binding.tvColorName.setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)

        val strokeColor = if (isSelected) primaryColor else outlineColor
        val strokeWidth = if (isSelected) 3.dpToPx(context) else 1.5f.dpToPx(context).toInt()

        val gd = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(item.color)
            setStroke(strokeWidth, strokeColor)
        }
        holder.binding.viewColorCircle.background = gd

        holder.binding.ivColorCheck.visibility = if (isSelected) View.VISIBLE else View.GONE
        val checkColor = if (isDarkColor(item.color)) Color.WHITE else Color.BLACK
        holder.binding.ivColorCheck.setColorFilter(checkColor)

        holder.itemView.setOnClickListener {
            val prev = selectedIndex
            selectedIndex = holder.bindingAdapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedIndex)
            onSelect(item)
        }
    }

    override fun getItemCount(): Int = colors.size

    private fun isDarkColor(color: Int): Boolean {
        val darkness = 1 - (0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)) / 255
        return darkness >= 0.5
    }
}

private fun Int.dpToPx(context: Context): Int = (this * context.resources.displayMetrics.density).toInt()
private fun Float.dpToPx(context: Context): Float = this * context.resources.displayMetrics.density
